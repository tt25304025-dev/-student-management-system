package com.thushan.studentmanagement.controller.attendance;

import com.thushan.studentmanagement.exception.DatabaseException;
import com.thushan.studentmanagement.exception.DuplicateRecordException;
import com.thushan.studentmanagement.exception.RecordNotFoundException;
import com.thushan.studentmanagement.exception.ValidationException;
import com.thushan.studentmanagement.model.Attendance;
import com.thushan.studentmanagement.model.Enrollment;
import com.thushan.studentmanagement.service.AttendanceService;
import com.thushan.studentmanagement.service.CourseService;
import com.thushan.studentmanagement.service.EnrollmentService;
import com.thushan.studentmanagement.service.StudentService;
import com.thushan.studentmanagement.util.AppUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

public class AttendanceServlet extends HttpServlet {

    private final AttendanceService attendanceService = new AttendanceService();
    private final CourseService courseService = new CourseService();
    private final StudentService studentService = new StudentService();
    private final EnrollmentService enrollmentService = new EnrollmentService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        request.setAttribute("activeMenu", "attendance");
        request.setAttribute("courses", courseService.getActiveCourses());
        request.setAttribute("students", studentService.getAllStudents());

        try {
            if ("/attendance".equals(path)) {
                Long courseId = AppUtil.parseLong(request.getParameter("courseId"));
                LocalDate date = AppUtil.parseDate(request.getParameter("attendanceDate"));
                if (date == null) {
                    date = LocalDate.now();
                }
                request.setAttribute("courseId", courseId);
                request.setAttribute("attendanceDate", date);

                if (courseId != null) {
                    List<Enrollment> enrolled = enrollmentService.getEnrollmentsByCourse(courseId)
                            .stream()
                            .filter(e -> "ENROLLED".equals(e.getStatus()))
                            .toList();
                    request.setAttribute("enrolledStudents", enrolled);
                }
                request.setAttribute("pageTitle", "出席登録");
                request.getRequestDispatcher("/WEB-INF/views/attendance/attendance-form.jsp")
                        .forward(request, response);
            } else if ("/attendance/history".equals(path)) {
                Long studentId = AppUtil.parseLong(request.getParameter("studentId"));
                Long courseId = AppUtil.parseLong(request.getParameter("courseId"));
                LocalDate date = AppUtil.parseDate(request.getParameter("attendanceDate"));
                request.setAttribute("records", attendanceService.getHistory(studentId, courseId, date));
                request.setAttribute("studentId", studentId);
                request.setAttribute("courseId", courseId);
                request.setAttribute("attendanceDate", date);
                request.setAttribute("pageTitle", "出席履歴");
                request.getRequestDispatcher("/WEB-INF/views/attendance/attendance-history.jsp")
                        .forward(request, response);
            } else {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (DatabaseException e) {
            AppUtil.setFlashError(request, e.getMessage());
            response.sendRedirect(request.getContextPath() + "/attendance");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        try {
            if ("/attendance".equals(path)) {
                Long courseId = AppUtil.parseLong(request.getParameter("courseId"));
                LocalDate date = AppUtil.parseDate(request.getParameter("attendanceDate"));
                String[] studentIds = request.getParameterValues("studentIds");

                if (courseId == null || date == null || studentIds == null) {
                    throw new ValidationException("コース、日付、学生は必須です");
                }

                int saved = 0;
                int skipped = 0;
                for (String studentIdValue : studentIds) {
                    Long studentId = AppUtil.parseLong(studentIdValue);
                    String status = request.getParameter("status_" + studentId);
                    String remark = request.getParameter("remark_" + studentId);
                    if (status == null || status.isBlank()) {
                        continue;
                    }
                    Attendance attendance = new Attendance();
                    attendance.setStudentId(studentId);
                    attendance.setCourseId(courseId);
                    attendance.setAttendanceDate(date);
                    attendance.setStatus(status);
                    attendance.setRemark(remark);
                    try {
                        attendanceService.saveAttendance(attendance);
                        saved++;
                    } catch (DuplicateRecordException e) {
                        // if already marked today, update instead of insert
                        List<Attendance> existing = attendanceService.getHistory(studentId, courseId, date);
                        if (!existing.isEmpty()) {
                            Attendance current = existing.get(0);
                            current.setStatus(status);
                            current.setRemark(remark);
                            attendanceService.updateAttendance(current);
                            saved++;
                        } else {
                            skipped++;
                        }
                    }
                }
                AppUtil.setFlashSuccess(request,
                        "出席を保存しました。処理件数: " + saved
                                + (skipped > 0 ? "、スキップ: " + skipped : ""));
                response.sendRedirect(request.getContextPath()
                        + "/attendance?courseId=" + courseId + "&attendanceDate=" + date);
            } else if ("/attendance/update".equals(path)) {
                Attendance attendance = new Attendance();
                attendance.setAttendanceId(AppUtil.parseLong(request.getParameter("attendanceId")));
                attendance.setStudentId(AppUtil.parseLong(request.getParameter("studentId")));
                attendance.setCourseId(AppUtil.parseLong(request.getParameter("courseId")));
                attendance.setAttendanceDate(AppUtil.parseDate(request.getParameter("attendanceDate")));
                attendance.setStatus(request.getParameter("status"));
                attendance.setRemark(request.getParameter("remark"));
                attendanceService.updateAttendance(attendance);
                AppUtil.setFlashSuccess(request, "出席を更新しました");
                response.sendRedirect(request.getContextPath() + "/attendance/history");
            } else {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (ValidationException | DuplicateRecordException | RecordNotFoundException e) {
            AppUtil.setFlashError(request, e.getMessage());
            response.sendRedirect(request.getContextPath() + "/attendance");
        } catch (DatabaseException e) {
            AppUtil.setFlashError(request, e.getMessage());
            response.sendRedirect(request.getContextPath() + "/attendance");
        }
    }
}
