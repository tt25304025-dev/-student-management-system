package com.thushan.studentmanagement.controller.result;

import com.thushan.studentmanagement.exception.DatabaseException;
import com.thushan.studentmanagement.exception.RecordNotFoundException;
import com.thushan.studentmanagement.exception.ValidationException;
import com.thushan.studentmanagement.model.ExaminationResult;
import com.thushan.studentmanagement.service.CourseService;
import com.thushan.studentmanagement.service.ResultService;
import com.thushan.studentmanagement.service.StudentService;
import com.thushan.studentmanagement.util.AppUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;

public class ResultServlet extends HttpServlet {

    private final ResultService resultService = new ResultService();
    private final StudentService studentService = new StudentService();
    private final CourseService courseService = new CourseService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        request.setAttribute("activeMenu", "results");
        request.setAttribute("students", studentService.getAllStudents());
        request.setAttribute("courses", courseService.getAllCourses());

        try {
            switch (path) {
                case "/results" -> {
                    Long studentId = AppUtil.parseLong(request.getParameter("studentId"));
                    Long courseId = AppUtil.parseLong(request.getParameter("courseId"));
                    request.setAttribute("results", resultService.filterResults(studentId, courseId));
                    request.setAttribute("studentId", studentId);
                    request.setAttribute("courseId", courseId);
                    request.setAttribute("pageTitle", "試験成績");
                    request.getRequestDispatcher("/WEB-INF/views/result/result-list.jsp")
                            .forward(request, response);
                }
                case "/results/add" -> showForm(request, response, null);
                case "/results/edit" -> {
                    ExaminationResult result = resultService.getResult(
                            AppUtil.parseLong(request.getParameter("id")));
                    showForm(request, response, result);
                }
                case "/results/view" -> {
                    request.setAttribute("result", resultService.getResult(
                            AppUtil.parseLong(request.getParameter("id"))));
                    request.setAttribute("pageTitle", "成績詳細");
                    request.getRequestDispatcher("/WEB-INF/views/result/result-view.jsp")
                            .forward(request, response);
                }
                default -> response.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (RecordNotFoundException | DatabaseException e) {
            AppUtil.setFlashError(request, e.getMessage());
            response.sendRedirect(request.getContextPath() + "/results");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        try {
            switch (path) {
                case "/results/add" -> {
                    resultService.addResult(buildResult(request, null));
                    AppUtil.setFlashSuccess(request, "成績を追加しました");
                    response.sendRedirect(request.getContextPath() + "/results");
                }
                case "/results/edit" -> {
                    Long id = AppUtil.parseLong(request.getParameter("resultId"));
                    resultService.updateResult(buildResult(request, id));
                    AppUtil.setFlashSuccess(request, "成績を更新しました");
                    response.sendRedirect(request.getContextPath() + "/results");
                }
                case "/results/delete" -> {
                    resultService.deleteResult(AppUtil.parseLong(request.getParameter("id")));
                    AppUtil.setFlashSuccess(request, "成績を削除しました");
                    response.sendRedirect(request.getContextPath() + "/results");
                }
                default -> response.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (ValidationException | RecordNotFoundException e) {
            request.setAttribute("errorMessage", e.getMessage());
            try {
                showForm(request, response,
                        buildResult(request, AppUtil.parseLong(request.getParameter("resultId"))));
            } catch (Exception ex) {
                AppUtil.setFlashError(request, e.getMessage());
                response.sendRedirect(request.getContextPath() + "/results");
            }
        } catch (DatabaseException e) {
            AppUtil.setFlashError(request, e.getMessage());
            response.sendRedirect(request.getContextPath() + "/results");
        }
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response,
                          ExaminationResult result) throws ServletException, IOException {
        request.setAttribute("result", result);
        request.setAttribute("students", studentService.getAllStudents());
        request.setAttribute("courses", courseService.getAllCourses());
        request.setAttribute("pageTitle", result == null || result.getResultId() == null
                ? "成績を追加" : "成績を編集");
        request.getRequestDispatcher("/WEB-INF/views/result/result-form.jsp").forward(request, response);
    }

    private ExaminationResult buildResult(HttpServletRequest request, Long id) {
        ExaminationResult result = new ExaminationResult();
        result.setResultId(id);
        result.setStudentId(AppUtil.parseLong(request.getParameter("studentId")));
        result.setCourseId(AppUtil.parseLong(request.getParameter("courseId")));
        result.setSubjectName(request.getParameter("subjectName"));
        result.setExamName(request.getParameter("examName"));
        String marks = request.getParameter("marks");
        if (marks != null && !marks.isBlank()) {
            try {
                result.setMarks(new BigDecimal(marks.trim()));
            } catch (NumberFormatException ignored) {
                result.setMarks(null);
            }
        }
        result.setExamDate(AppUtil.parseDate(request.getParameter("examDate")));
        result.setRemark(request.getParameter("remark"));
        return result;
    }
}
