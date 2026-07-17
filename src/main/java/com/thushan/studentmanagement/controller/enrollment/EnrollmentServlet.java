package com.thushan.studentmanagement.controller.enrollment;

import com.thushan.studentmanagement.exception.DatabaseException;
import com.thushan.studentmanagement.exception.DuplicateRecordException;
import com.thushan.studentmanagement.exception.RecordNotFoundException;
import com.thushan.studentmanagement.exception.ValidationException;
import com.thushan.studentmanagement.model.Enrollment;
import com.thushan.studentmanagement.service.CourseService;
import com.thushan.studentmanagement.service.EnrollmentService;
import com.thushan.studentmanagement.service.StudentService;
import com.thushan.studentmanagement.util.AppUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public class EnrollmentServlet extends HttpServlet {

    private final EnrollmentService enrollmentService = new EnrollmentService();
    private final StudentService studentService = new StudentService();
    private final CourseService courseService = new CourseService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        request.setAttribute("activeMenu", "enrollments");

        try {
            switch (path) {
                case "/enrollments" -> {
                    Long courseId = AppUtil.parseLong(request.getParameter("courseId"));
                    String academicYear = request.getParameter("academicYear");
                    request.setAttribute("enrollments",
                            enrollmentService.filterEnrollments(courseId, academicYear));
                    request.setAttribute("courses", courseService.getAllCourses());
                    request.setAttribute("courseId", courseId);
                    request.setAttribute("academicYear", academicYear);
                    request.setAttribute("pageTitle", "履修登録");
                    request.getRequestDispatcher("/WEB-INF/views/enrollment/enrollment-list.jsp")
                            .forward(request, response);
                }
                case "/enrollments/add" -> showForm(request, response, null);
                case "/enrollments/edit" -> {
                    Enrollment enrollment = enrollmentService.getEnrollment(
                            AppUtil.parseLong(request.getParameter("id")));
                    showForm(request, response, enrollment);
                }
                case "/enrollments/view" -> {
                    request.setAttribute("enrollment", enrollmentService.getEnrollment(
                            AppUtil.parseLong(request.getParameter("id"))));
                    request.setAttribute("pageTitle", "履修詳細");
                    request.getRequestDispatcher("/WEB-INF/views/enrollment/enrollment-view.jsp")
                            .forward(request, response);
                }
                default -> response.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (RecordNotFoundException | DatabaseException e) {
            AppUtil.setFlashError(request, e.getMessage());
            response.sendRedirect(request.getContextPath() + "/enrollments");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        try {
            switch (path) {
                case "/enrollments/add" -> {
                    enrollmentService.addEnrollment(buildEnrollment(request, null));
                    AppUtil.setFlashSuccess(request, "履修を登録しました");
                    response.sendRedirect(request.getContextPath() + "/enrollments");
                }
                case "/enrollments/edit" -> {
                    Long id = AppUtil.parseLong(request.getParameter("enrollmentId"));
                    enrollmentService.updateEnrollment(buildEnrollment(request, id));
                    AppUtil.setFlashSuccess(request, "履修情報を更新しました");
                    response.sendRedirect(request.getContextPath() + "/enrollments");
                }
                case "/enrollments/delete" -> {
                    enrollmentService.deleteEnrollment(AppUtil.parseLong(request.getParameter("id")));
                    AppUtil.setFlashSuccess(request, "履修登録を削除しました");
                    response.sendRedirect(request.getContextPath() + "/enrollments");
                }
                default -> response.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (ValidationException | DuplicateRecordException | RecordNotFoundException e) {
            request.setAttribute("errorMessage", e.getMessage());
            try {
                showForm(request, response,
                        buildEnrollment(request, AppUtil.parseLong(request.getParameter("enrollmentId"))));
            } catch (Exception ex) {
                AppUtil.setFlashError(request, e.getMessage());
                response.sendRedirect(request.getContextPath() + "/enrollments");
            }
        } catch (DatabaseException e) {
            AppUtil.setFlashError(request, e.getMessage());
            response.sendRedirect(request.getContextPath() + "/enrollments");
        }
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response, Enrollment enrollment)
            throws ServletException, IOException {
        request.setAttribute("enrollment", enrollment);
        request.setAttribute("students", studentService.getAllStudents());
        request.setAttribute("courses", courseService.getActiveCourses());
        request.setAttribute("pageTitle", enrollment == null || enrollment.getEnrollmentId() == null
                ? "履修を登録" : "履修を編集");
        request.getRequestDispatcher("/WEB-INF/views/enrollment/enrollment-form.jsp")
                .forward(request, response);
    }

    private Enrollment buildEnrollment(HttpServletRequest request, Long id) {
        Enrollment enrollment = new Enrollment();
        enrollment.setEnrollmentId(id);
        enrollment.setStudentId(AppUtil.parseLong(request.getParameter("studentId")));
        enrollment.setCourseId(AppUtil.parseLong(request.getParameter("courseId")));
        enrollment.setEnrollmentDate(AppUtil.parseDate(request.getParameter("enrollmentDate")));
        enrollment.setAcademicYear(request.getParameter("academicYear"));
        enrollment.setStatus(request.getParameter("status"));
        return enrollment;
    }
}
