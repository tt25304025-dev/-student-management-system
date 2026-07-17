package com.thushan.studentmanagement.service;

import com.thushan.studentmanagement.dao.DashboardDAO;
import com.thushan.studentmanagement.dao.impl.DashboardDAOImpl;
import com.thushan.studentmanagement.model.DashboardSummary;

import java.util.List;
import java.util.Map;

public class DashboardService {

    private final DashboardDAO dashboardDAO = new DashboardDAOImpl();

    public DashboardSummary getDashboardSummary() {
        return dashboardDAO.getSummary();
    }

    public List<Map<String, Object>> getStudentsByStatus() {
        return dashboardDAO.getStudentsByStatus();
    }

    public List<Map<String, Object>> getStudentsByCourse() {
        return dashboardDAO.getStudentsByCourse();
    }

    public List<Map<String, Object>> getAttendanceSummary() {
        return dashboardDAO.getAttendanceSummary();
    }

    public List<Map<String, Object>> getResultSummary() {
        return dashboardDAO.getResultSummary();
    }

    public List<Map<String, Object>> getCourseEnrollmentCount() {
        return dashboardDAO.getCourseEnrollmentCount();
    }
}
