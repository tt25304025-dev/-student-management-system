package com.thushan.studentmanagement.dao.impl;

import com.thushan.studentmanagement.dao.DashboardDAO;
import com.thushan.studentmanagement.dao.StudentDAO;
import com.thushan.studentmanagement.exception.DatabaseException;
import com.thushan.studentmanagement.model.DashboardSummary;
import com.thushan.studentmanagement.util.DBConnection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DashboardDAOImpl implements DashboardDAO {

    private static final Logger LOGGER = LoggerFactory.getLogger(DashboardDAOImpl.class);
    private final StudentDAO studentDAO = new StudentDAOImpl();

    @Override
    public DashboardSummary getSummary() {
        DashboardSummary summary = new DashboardSummary();
        try (Connection conn = DBConnection.getConnection()) {
            summary.setTotalStudents(count(conn, "SELECT COUNT(*) FROM SMS_STUDENTS"));
            summary.setTotalTeachers(count(conn, "SELECT COUNT(*) FROM SMS_TEACHERS"));
            summary.setTotalCourses(count(conn, "SELECT COUNT(*) FROM SMS_COURSES"));
            summary.setTotalEnrollments(count(conn, "SELECT COUNT(*) FROM SMS_ENROLLMENTS WHERE STATUS = 'ENROLLED'"));
            summary.setTodayAttendanceCount(count(conn,
                    "SELECT COUNT(*) FROM SMS_ATTENDANCE WHERE ATTENDANCE_DATE = TRUNC(SYSDATE)"));
            summary.setRecentStudents(studentDAO.findRecent(5));
            summary.setCourseEnrollmentSummary(getCourseEnrollmentCount());
            return summary;
        } catch (SQLException e) {
            LOGGER.error("Error loading dashboard summary", e);
            throw new DatabaseException("ダッシュボードを読み込めません", e);
        }
    }

    @Override
    public List<Map<String, Object>> getStudentsByStatus() {
        String sql = "SELECT STATUS, COUNT(*) AS TOTAL FROM SMS_STUDENTS GROUP BY STATUS ORDER BY STATUS";
        return queryReport(sql, "STATUS", "TOTAL");
    }

    @Override
    public List<Map<String, Object>> getStudentsByCourse() {
        String sql = "SELECT c.COURSE_CODE, c.COURSE_NAME, COUNT(e.ENROLLMENT_ID) AS TOTAL "
                + "FROM SMS_COURSES c "
                + "LEFT JOIN SMS_ENROLLMENTS e ON c.COURSE_ID = e.COURSE_ID AND e.STATUS = 'ENROLLED' "
                + "GROUP BY c.COURSE_CODE, c.COURSE_NAME ORDER BY c.COURSE_CODE";
        return queryNamed(sql);
    }

    @Override
    public List<Map<String, Object>> getAttendanceSummary() {
        String sql = "SELECT STATUS, COUNT(*) AS TOTAL FROM SMS_ATTENDANCE GROUP BY STATUS ORDER BY STATUS";
        return queryReport(sql, "STATUS", "TOTAL");
    }

    @Override
    public List<Map<String, Object>> getResultSummary() {
        String sql = "SELECT GRADE, COUNT(*) AS TOTAL FROM SMS_RESULTS GROUP BY GRADE ORDER BY GRADE";
        return queryReport(sql, "GRADE", "TOTAL");
    }

    @Override
    public List<Map<String, Object>> getCourseEnrollmentCount() {
        return getStudentsByCourse();
    }

    private int count(Connection conn, String sql) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private List<Map<String, Object>> queryReport(String sql, String keyCol, String valueCol) {
        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("label", rs.getString(keyCol));
                row.put("total", rs.getInt(valueCol));
                list.add(row);
            }
            return list;
        } catch (SQLException e) {
            LOGGER.error("Error running report query", e);
            throw new DatabaseException("レポートデータを読み込めません", e);
        }
    }

    private List<Map<String, Object>> queryNamed(String sql) {
        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                row.put("courseCode", rs.getString("COURSE_CODE"));
                row.put("courseName", rs.getString("COURSE_NAME"));
                row.put("total", rs.getInt("TOTAL"));
                list.add(row);
            }
            return list;
        } catch (SQLException e) {
            LOGGER.error("Error running enrollment summary", e);
            throw new DatabaseException("履修サマリーを読み込めません", e);
        }
    }
}
