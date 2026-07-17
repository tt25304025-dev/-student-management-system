package com.thushan.studentmanagement.controller.teacher;

import com.thushan.studentmanagement.exception.DatabaseException;
import com.thushan.studentmanagement.exception.DuplicateRecordException;
import com.thushan.studentmanagement.exception.RecordNotFoundException;
import com.thushan.studentmanagement.exception.ValidationException;
import com.thushan.studentmanagement.model.Teacher;
import com.thushan.studentmanagement.service.TeacherService;
import com.thushan.studentmanagement.util.AppUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public class TeacherServlet extends HttpServlet {

    private final TeacherService teacherService = new TeacherService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        request.setAttribute("activeMenu", "teachers");

        try {
            switch (path) {
                case "/teachers" -> {
                    String keyword = request.getParameter("q");
                    request.setAttribute("teachers", teacherService.searchTeachers(keyword));
                    request.setAttribute("q", keyword);
                    request.setAttribute("pageTitle", "教員");
                    request.getRequestDispatcher("/WEB-INF/views/teacher/teacher-list.jsp")
                            .forward(request, response);
                }
                case "/teachers/add" -> showForm(request, response, null);
                case "/teachers/edit" -> {
                    Teacher teacher = teacherService.getTeacher(AppUtil.parseLong(request.getParameter("id")));
                    showForm(request, response, teacher);
                }
                case "/teachers/view" -> {
                    request.setAttribute("teacher",
                            teacherService.getTeacher(AppUtil.parseLong(request.getParameter("id"))));
                    request.setAttribute("pageTitle", "教員詳細");
                    request.getRequestDispatcher("/WEB-INF/views/teacher/teacher-view.jsp")
                            .forward(request, response);
                }
                default -> response.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (RecordNotFoundException | DatabaseException e) {
            AppUtil.setFlashError(request, e.getMessage());
            response.sendRedirect(request.getContextPath() + "/teachers");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        try {
            switch (path) {
                case "/teachers/add" -> {
                    teacherService.addTeacher(buildTeacher(request, null));
                    AppUtil.setFlashSuccess(request, "教員を追加しました");
                    response.sendRedirect(request.getContextPath() + "/teachers");
                }
                case "/teachers/edit" -> {
                    Long id = AppUtil.parseLong(request.getParameter("teacherId"));
                    teacherService.updateTeacher(buildTeacher(request, id));
                    AppUtil.setFlashSuccess(request, "教員を更新しました");
                    response.sendRedirect(request.getContextPath() + "/teachers");
                }
                case "/teachers/delete" -> {
                    teacherService.deleteTeacher(AppUtil.parseLong(request.getParameter("id")));
                    AppUtil.setFlashSuccess(request, "教員を削除しました");
                    response.sendRedirect(request.getContextPath() + "/teachers");
                }
                default -> response.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (ValidationException | DuplicateRecordException | RecordNotFoundException e) {
            request.setAttribute("errorMessage", e.getMessage());
            try {
                showForm(request, response, buildTeacher(request, AppUtil.parseLong(request.getParameter("teacherId"))));
            } catch (Exception ex) {
                AppUtil.setFlashError(request, e.getMessage());
                response.sendRedirect(request.getContextPath() + "/teachers");
            }
        } catch (DatabaseException e) {
            AppUtil.setFlashError(request, e.getMessage());
            response.sendRedirect(request.getContextPath() + "/teachers");
        }
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response, Teacher teacher)
            throws ServletException, IOException {
        request.setAttribute("teacher", teacher);
        request.setAttribute("pageTitle", teacher == null || teacher.getTeacherId() == null
                ? "教員を追加" : "教員を編集");
        request.getRequestDispatcher("/WEB-INF/views/teacher/teacher-form.jsp").forward(request, response);
    }

    private Teacher buildTeacher(HttpServletRequest request, Long id) {
        Teacher teacher = new Teacher();
        teacher.setTeacherId(id);
        teacher.setEmployeeNo(request.getParameter("employeeNo"));
        teacher.setFirstName(request.getParameter("firstName"));
        teacher.setLastName(request.getParameter("lastName"));
        teacher.setEmail(request.getParameter("email"));
        teacher.setPhone(request.getParameter("phone"));
        teacher.setSpecialization(request.getParameter("specialization"));
        teacher.setHireDate(AppUtil.parseDate(request.getParameter("hireDate")));
        teacher.setStatus(request.getParameter("status"));
        return teacher;
    }
}
