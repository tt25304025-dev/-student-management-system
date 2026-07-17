package com.thushan.studentmanagement.dao;

import com.thushan.studentmanagement.model.DashboardSummary;

import java.util.List;
import java.util.Map;

public interface DashboardDAO {
    DashboardSummary getSummary();

    List<Map<String, Object>> getStudentsByStatus();

    List<Map<String, Object>> getStudentsByCourse();

    List<Map<String, Object>> getAttendanceSummary();

    List<Map<String, Object>> getResultSummary();

    List<Map<String, Object>> getCourseEnrollmentCount();
}
