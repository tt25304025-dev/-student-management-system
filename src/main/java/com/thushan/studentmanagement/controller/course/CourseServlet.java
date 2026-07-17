package com.thushan.studentmanagement.controller.course;

import com.thushan.studentmanagement.exception.DatabaseException;
import com.thushan.studentmanagement.exception.DuplicateRecordException;
import com.thushan.studentmanagement.exception.RecordNotFoundException;
import com.thushan.studentmanagement.exception.ValidationException;
import com.thushan.studentmanagement.model.Course;
import com.thushan.studentmanagement.service.CourseService;
import com.thushan.studentmanagement.util.AppUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;

public class CourseServlet extends HttpServlet {

    private final CourseService courseService = new CourseService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        request.setAttribute("activeMenu", "courses");

        try {
            switch (path) {
                case "/courses" -> {
                    String keyword = request.getParameter("q");
                    request.setAttribute("courses", courseService.searchCourses(keyword));
                    request.setAttribute("q", keyword);
                    request.setAttribute("pageTitle", "コース");
                    request.getRequestDispatcher("/WEB-INF/views/course/course-list.jsp")
                            .forward(request, response);
                }
                case "/courses/add" -> showForm(request, response, null);
                case "/courses/edit" -> {
                    Course course = courseService.getCourse(AppUtil.parseLong(request.getParameter("id")));
                    showForm(request, response, course);
                }
                case "/courses/view" -> {
                    request.setAttribute("course",
                            courseService.getCourse(AppUtil.parseLong(request.getParameter("id"))));
                    request.setAttribute("pageTitle", "コース詳細");
                    request.getRequestDispatcher("/WEB-INF/views/course/course-view.jsp")
                            .forward(request, response);
                }
                default -> response.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (RecordNotFoundException | DatabaseException e) {
            AppUtil.setFlashError(request, e.getMessage());
            response.sendRedirect(request.getContextPath() + "/courses");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        try {
            switch (path) {
                case "/courses/add" -> {
                    courseService.addCourse(buildCourse(request, null));
                    AppUtil.setFlashSuccess(request, "コースを追加しました");
                    response.sendRedirect(request.getContextPath() + "/courses");
                }
                case "/courses/edit" -> {
                    Long id = AppUtil.parseLong(request.getParameter("courseId"));
                    courseService.updateCourse(buildCourse(request, id));
                    AppUtil.setFlashSuccess(request, "コースを更新しました");
                    response.sendRedirect(request.getContextPath() + "/courses");
                }
                case "/courses/delete" -> {
                    courseService.deleteCourse(AppUtil.parseLong(request.getParameter("id")));
                    AppUtil.setFlashSuccess(request, "コースを削除しました");
                    response.sendRedirect(request.getContextPath() + "/courses");
                }
                default -> response.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (ValidationException | DuplicateRecordException | RecordNotFoundException e) {
            request.setAttribute("errorMessage", e.getMessage());
            try {
                showForm(request, response, buildCourse(request, AppUtil.parseLong(request.getParameter("courseId"))));
            } catch (Exception ex) {
                AppUtil.setFlashError(request, e.getMessage());
                response.sendRedirect(request.getContextPath() + "/courses");
            }
        } catch (DatabaseException e) {
            AppUtil.setFlashError(request, e.getMessage());
            response.sendRedirect(request.getContextPath() + "/courses");
        }
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response, Course course)
            throws ServletException, IOException {
        request.setAttribute("course", course);
        request.setAttribute("pageTitle", course == null || course.getCourseId() == null
                ? "コースを追加" : "コースを編集");
        request.getRequestDispatcher("/WEB-INF/views/course/course-form.jsp").forward(request, response);
    }

    private Course buildCourse(HttpServletRequest request, Long id) {
        Course course = new Course();
        course.setCourseId(id);
        course.setCourseCode(request.getParameter("courseCode"));
        course.setCourseName(request.getParameter("courseName"));
        course.setDescription(request.getParameter("description"));
        course.setDurationMonths(AppUtil.parseInteger(request.getParameter("durationMonths")));
        String fee = request.getParameter("courseFee");
        if (fee != null && !fee.isBlank()) {
            try {
                course.setCourseFee(new BigDecimal(fee.trim()));
            } catch (NumberFormatException ignored) {
                course.setCourseFee(null);
            }
        }
        course.setStatus(request.getParameter("status"));
        return course;
    }
}
