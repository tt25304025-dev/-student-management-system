package com.thushan.studentmanagement.controller.student;

import com.thushan.studentmanagement.exception.DatabaseException;
import com.thushan.studentmanagement.exception.DuplicateRecordException;
import com.thushan.studentmanagement.exception.RecordNotFoundException;
import com.thushan.studentmanagement.exception.ValidationException;
import com.thushan.studentmanagement.model.Student;
import com.thushan.studentmanagement.service.StudentService;
import com.thushan.studentmanagement.util.AppUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public class StudentServlet extends HttpServlet {

    private final StudentService studentService = new StudentService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        request.setAttribute("activeMenu", "students");

        try {
            switch (path) {
                case "/students" -> showList(request, response);
                case "/students/add" -> showForm(request, response, null);
                case "/students/edit" -> {
                    Long id = AppUtil.parseLong(request.getParameter("id"));
                    Student student = studentService.getStudent(id);
                    showForm(request, response, student);
                }
                case "/students/view" -> {
                    Long id = AppUtil.parseLong(request.getParameter("id"));
                    request.setAttribute("student", studentService.getStudent(id));
                    request.setAttribute("pageTitle", "学生詳細");
                    request.getRequestDispatcher("/WEB-INF/views/student/student-view.jsp")
                            .forward(request, response);
                }
                case "/students/delete" -> {
                    response.sendRedirect(request.getContextPath() + "/students");
                }
                default -> response.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (RecordNotFoundException e) {
            AppUtil.setFlashError(request, e.getMessage());
            response.sendRedirect(request.getContextPath() + "/students");
        } catch (DatabaseException e) {
            AppUtil.setFlashError(request, e.getMessage());
            response.sendRedirect(request.getContextPath() + "/students");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();

        try {
            switch (path) {
                case "/students/add" -> {
                    Student student = buildStudent(request, null);
                    studentService.addStudent(student);
                    AppUtil.setFlashSuccess(request, "学生を追加しました");
                    response.sendRedirect(request.getContextPath() + "/students");
                }
                case "/students/edit" -> {
                    Long id = AppUtil.parseLong(request.getParameter("studentId"));
                    Student student = buildStudent(request, id);
                    studentService.updateStudent(student);
                    AppUtil.setFlashSuccess(request, "学生を更新しました");
                    response.sendRedirect(request.getContextPath() + "/students");
                }
                case "/students/delete" -> {
                    Long id = AppUtil.parseLong(request.getParameter("id"));
                    studentService.deleteStudent(id);
                    AppUtil.setFlashSuccess(request, "学生を削除しました");
                    response.sendRedirect(request.getContextPath() + "/students");
                }
                default -> response.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (ValidationException | DuplicateRecordException | RecordNotFoundException e) {
            request.setAttribute("errorMessage", e.getMessage());
            Student student = buildStudent(request, AppUtil.parseLong(request.getParameter("studentId")));
            try {
                showForm(request, response, student);
            } catch (Exception ex) {
                AppUtil.setFlashError(request, e.getMessage());
                response.sendRedirect(request.getContextPath() + "/students");
            }
        } catch (DatabaseException e) {
            AppUtil.setFlashError(request, e.getMessage());
            response.sendRedirect(request.getContextPath() + "/students");
        }
    }

    private void showList(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String name = request.getParameter("name");
        String registrationNo = request.getParameter("registrationNo");
        String status = request.getParameter("status");
        request.setAttribute("students", studentService.searchStudents(name, registrationNo, status));
        request.setAttribute("name", name);
        request.setAttribute("registrationNo", registrationNo);
        request.setAttribute("status", status);
        request.setAttribute("statusOptions", studentService.getStatusOptions());
        request.setAttribute("pageTitle", "学生");
        request.getRequestDispatcher("/WEB-INF/views/student/student-list.jsp").forward(request, response);
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response, Student student)
            throws ServletException, IOException {
        request.setAttribute("student", student);
        request.setAttribute("statusOptions", studentService.getStatusOptions());
        request.setAttribute("pageTitle", student == null || student.getStudentId() == null
                ? "学生を追加" : "学生を編集");
        request.getRequestDispatcher("/WEB-INF/views/student/student-form.jsp").forward(request, response);
    }

    private Student buildStudent(HttpServletRequest request, Long id) {
        Student student = new Student();
        student.setStudentId(id);
        student.setRegistrationNo(request.getParameter("registrationNo"));
        student.setFirstName(request.getParameter("firstName"));
        student.setLastName(request.getParameter("lastName"));
        student.setDateOfBirth(AppUtil.parseDate(request.getParameter("dateOfBirth")));
        student.setGender(request.getParameter("gender"));
        student.setEmail(request.getParameter("email"));
        student.setPhone(request.getParameter("phone"));
        student.setAddress(request.getParameter("address"));
        student.setEnrollmentDate(AppUtil.parseDate(request.getParameter("enrollmentDate")));
        student.setStatus(request.getParameter("status"));
        return student;
    }
}
