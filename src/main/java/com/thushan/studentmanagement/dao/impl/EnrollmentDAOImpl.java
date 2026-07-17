package com.thushan.studentmanagement.dao.impl;

import com.thushan.studentmanagement.dao.EnrollmentDAO;
import com.thushan.studentmanagement.exception.DatabaseException;
import com.thushan.studentmanagement.model.Enrollment;
import com.thushan.studentmanagement.util.AppUtil;
import com.thushan.studentmanagement.util.DBConnection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EnrollmentDAOImpl implements EnrollmentDAO {

    private static final Logger LOGGER = LoggerFactory.getLogger(EnrollmentDAOImpl.class);

    private static final String BASE_SELECT =
            "SELECT e.ENROLLMENT_ID, e.STUDENT_ID, e.COURSE_ID, e.ENROLLMENT_DATE, e.ACADEMIC_YEAR, "
                    + "e.STATUS, e.CREATED_AT, "
                    + "s.LAST_NAME || ' ' || s.FIRST_NAME AS STUDENT_NAME, s.REGISTRATION_NO, "
                    + "c.COURSE_CODE, c.COURSE_NAME "
                    + "FROM SMS_ENROLLMENTS e "
                    + "JOIN SMS_STUDENTS s ON e.STUDENT_ID = s.STUDENT_ID "
                    + "JOIN SMS_COURSES c ON e.COURSE_ID = c.COURSE_ID";

    @Override
    public List<Enrollment> findAll() {
        return filter(null, null);
    }

    @Override
    public List<Enrollment> filter(Long courseId, String academicYear) {
        List<Enrollment> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(BASE_SELECT + " WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (courseId != null) {
            sql.append(" AND e.COURSE_ID = ?");
            params.add(courseId);
        }
        if (academicYear != null && !academicYear.isBlank()) {
            sql.append(" AND e.ACADEMIC_YEAR = ?");
            params.add(academicYear.trim());
        }
        sql.append(" ORDER BY e.ENROLLMENT_ID DESC");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            LOGGER.error("Error filtering enrollments", e);
            throw new DatabaseException("履修一覧を読み込めません", e);
        }
    }

    @Override
    public Optional<Enrollment> findById(Long id) {
        String sql = BASE_SELECT + " WHERE e.ENROLLMENT_ID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            LOGGER.error("Error finding enrollment {}", id, e);
            throw new DatabaseException("履修情報を読み込めません", e);
        }
    }

    @Override
    public boolean existsActiveEnrollment(Long studentId, Long courseId, Long excludeId) {
        String sql = "SELECT COUNT(*) FROM SMS_ENROLLMENTS "
                + "WHERE STUDENT_ID = ? AND COURSE_ID = ? AND STATUS = 'ENROLLED'"
                + (excludeId != null ? " AND ENROLLMENT_ID <> ?" : "");
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            ps.setLong(2, courseId);
            if (excludeId != null) {
                ps.setLong(3, excludeId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            LOGGER.error("Error checking duplicate enrollment", e);
            throw new DatabaseException("履修情報を確認できません", e);
        }
    }

    @Override
    public List<Enrollment> findByCourseId(Long courseId) {
        return filter(courseId, null);
    }

    @Override
    public Long insert(Enrollment enrollment) {
        String sql = "INSERT INTO SMS_ENROLLMENTS (ENROLLMENT_ID, STUDENT_ID, COURSE_ID, "
                + "ENROLLMENT_DATE, ACADEMIC_YEAR, STATUS) "
                + "VALUES (SMS_ENROLLMENT_SEQ.NEXTVAL, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, new String[]{"ENROLLMENT_ID"})) {
            ps.setLong(1, enrollment.getStudentId());
            ps.setLong(2, enrollment.getCourseId());
            ps.setDate(3, AppUtil.toSqlDate(enrollment.getEnrollmentDate()));
            ps.setString(4, enrollment.getAcademicYear());
            ps.setString(5, enrollment.getStatus());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
            return null;
        } catch (SQLException e) {
            LOGGER.error("Error inserting enrollment", e);
            throw new DatabaseException("履修を保存できません", e);
        }
    }

    @Override
    public void update(Enrollment enrollment) {
        String sql = "UPDATE SMS_ENROLLMENTS SET STUDENT_ID=?, COURSE_ID=?, ENROLLMENT_DATE=?, "
                + "ACADEMIC_YEAR=?, STATUS=? WHERE ENROLLMENT_ID=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, enrollment.getStudentId());
            ps.setLong(2, enrollment.getCourseId());
            ps.setDate(3, AppUtil.toSqlDate(enrollment.getEnrollmentDate()));
            ps.setString(4, enrollment.getAcademicYear());
            ps.setString(5, enrollment.getStatus());
            ps.setLong(6, enrollment.getEnrollmentId());
            ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.error("Error updating enrollment {}", enrollment.getEnrollmentId(), e);
            throw new DatabaseException("履修を更新できません", e);
        }
    }

    @Override
    public void delete(Long id) {
        String sql = "DELETE FROM SMS_ENROLLMENTS WHERE ENROLLMENT_ID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.error("Error deleting enrollment {}", id, e);
            throw new DatabaseException("履修を削除できません", e);
        }
    }

    private Enrollment mapRow(ResultSet rs) throws SQLException {
        Enrollment e = new Enrollment();
        e.setEnrollmentId(rs.getLong("ENROLLMENT_ID"));
        e.setStudentId(rs.getLong("STUDENT_ID"));
        e.setCourseId(rs.getLong("COURSE_ID"));
        e.setEnrollmentDate(AppUtil.toLocalDate(rs.getDate("ENROLLMENT_DATE")));
        e.setAcademicYear(rs.getString("ACADEMIC_YEAR"));
        e.setStatus(rs.getString("STATUS"));
        e.setCreatedAt(AppUtil.toLocalDateTime(rs.getTimestamp("CREATED_AT")));
        e.setStudentName(rs.getString("STUDENT_NAME"));
        e.setRegistrationNo(rs.getString("REGISTRATION_NO"));
        e.setCourseCode(rs.getString("COURSE_CODE"));
        e.setCourseName(rs.getString("COURSE_NAME"));
        return e;
    }
}
