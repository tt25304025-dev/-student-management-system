package com.thushan.studentmanagement.controller.report;

import com.thushan.studentmanagement.service.DashboardService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public class ReportServlet extends HttpServlet {

    private final DashboardService dashboardService = new DashboardService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("activeMenu", "reports");
        request.setAttribute("pageTitle", "レポート");
        request.setAttribute("studentsByStatus", dashboardService.getStudentsByStatus());
        request.setAttribute("studentsByCourse", dashboardService.getStudentsByCourse());
        request.setAttribute("attendanceSummary", dashboardService.getAttendanceSummary());
        request.setAttribute("resultSummary", dashboardService.getResultSummary());
        request.setAttribute("courseEnrollmentCount", dashboardService.getCourseEnrollmentCount());
        request.getRequestDispatcher("/WEB-INF/views/report/reports.jsp").forward(request, response);
    }
}
