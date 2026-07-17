package com.thushan.studentmanagement.dao.impl;

import com.thushan.studentmanagement.dao.AttendanceDAO;
import com.thushan.studentmanagement.exception.DatabaseException;
import com.thushan.studentmanagement.model.Attendance;
import com.thushan.studentmanagement.util.AppUtil;
import com.thushan.studentmanagement.util.DBConnection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AttendanceDAOImpl implements AttendanceDAO {

    private static final Logger LOGGER = LoggerFactory.getLogger(AttendanceDAOImpl.class);

    private static final String BASE_SELECT =
            "SELECT a.ATTENDANCE_ID, a.STUDENT_ID, a.COURSE_ID, a.ATTENDANCE_DATE, a.STATUS, "
                    + "a.REMARK, a.CREATED_AT, "
                    + "s.LAST_NAME || ' ' || s.FIRST_NAME AS STUDENT_NAME, s.REGISTRATION_NO, "
                    + "c.COURSE_CODE, c.COURSE_NAME "
                    + "FROM SMS_ATTENDANCE a "
                    + "JOIN SMS_STUDENTS s ON a.STUDENT_ID = s.STUDENT_ID "
                    + "JOIN SMS_COURSES c ON a.COURSE_ID = c.COURSE_ID";

    @Override
    public List<Attendance> findHistory(Long studentId, Long courseId, LocalDate date) {
        List<Attendance> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(BASE_SELECT + " WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (studentId != null) {
            sql.append(" AND a.STUDENT_ID = ?");
            params.add(studentId);
        }
        if (courseId != null) {
            sql.append(" AND a.COURSE_ID = ?");
            params.add(courseId);
        }
        if (date != null) {
            sql.append(" AND a.ATTENDANCE_DATE = ?");
            params.add(AppUtil.toSqlDate(date));
        }
        sql.append(" ORDER BY a.ATTENDANCE_DATE DESC, a.ATTENDANCE_ID DESC");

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
            LOGGER.error("Error loading attendance history", e);
            throw new DatabaseException("出席履歴を読み込めません", e);
        }
    }

    @Override
    public Optional<Attendance> findById(Long id) {
        String sql = BASE_SELECT + " WHERE a.ATTENDANCE_ID = ?";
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
            LOGGER.error("Error finding attendance {}", id, e);
            throw new DatabaseException("出席情報を読み込めません", e);
        }
    }

    @Override
    public boolean exists(Long studentId, Long courseId, LocalDate date, Long excludeId) {
        String sql = "SELECT COUNT(*) FROM SMS_ATTENDANCE "
                + "WHERE STUDENT_ID = ? AND COURSE_ID = ? AND ATTENDANCE_DATE = ?"
                + (excludeId != null ? " AND ATTENDANCE_ID <> ?" : "");
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            ps.setLong(2, courseId);
            ps.setDate(3, AppUtil.toSqlDate(date));
            if (excludeId != null) {
                ps.setLong(4, excludeId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            LOGGER.error("Error checking duplicate attendance", e);
            throw new DatabaseException("出席情報を確認できません", e);
        }
    }

    @Override
    public Long insert(Attendance attendance) {
        String sql = "INSERT INTO SMS_ATTENDANCE (ATTENDANCE_ID, STUDENT_ID, COURSE_ID, "
                + "ATTENDANCE_DATE, STATUS, REMARK) "
                + "VALUES (SMS_ATTENDANCE_SEQ.NEXTVAL, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, new String[]{"ATTENDANCE_ID"})) {
            ps.setLong(1, attendance.getStudentId());
            ps.setLong(2, attendance.getCourseId());
            ps.setDate(3, AppUtil.toSqlDate(attendance.getAttendanceDate()));
            ps.setString(4, attendance.getStatus());
            ps.setString(5, attendance.getRemark());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
            return null;
        } catch (SQLException e) {
            LOGGER.error("Error inserting attendance", e);
            throw new DatabaseException("出席を保存できません", e);
        }
    }

    @Override
    public void update(Attendance attendance) {
        String sql = "UPDATE SMS_ATTENDANCE SET STUDENT_ID=?, COURSE_ID=?, ATTENDANCE_DATE=?, "
                + "STATUS=?, REMARK=? WHERE ATTENDANCE_ID=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, attendance.getStudentId());
            ps.setLong(2, attendance.getCourseId());
            ps.setDate(3, AppUtil.toSqlDate(attendance.getAttendanceDate()));
            ps.setString(4, attendance.getStatus());
            ps.setString(5, attendance.getRemark());
            ps.setLong(6, attendance.getAttendanceId());
            ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.error("Error updating attendance {}", attendance.getAttendanceId(), e);
            throw new DatabaseException("出席を更新できません", e);
        }
    }

    @Override
    public void delete(Long id) {
        String sql = "DELETE FROM SMS_ATTENDANCE WHERE ATTENDANCE_ID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.error("Error deleting attendance {}", id, e);
            throw new DatabaseException("出席を削除できません", e);
        }
    }

    @Override
    public int countToday() {
        String sql = "SELECT COUNT(*) FROM SMS_ATTENDANCE WHERE ATTENDANCE_DATE = TRUNC(SYSDATE)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) {
            LOGGER.error("Error counting today's attendance", e);
            throw new DatabaseException("出席件数を取得できません", e);
        }
    }

    private Attendance mapRow(ResultSet rs) throws SQLException {
        Attendance a = new Attendance();
        a.setAttendanceId(rs.getLong("ATTENDANCE_ID"));
        a.setStudentId(rs.getLong("STUDENT_ID"));
        a.setCourseId(rs.getLong("COURSE_ID"));
        a.setAttendanceDate(AppUtil.toLocalDate(rs.getDate("ATTENDANCE_DATE")));
        a.setStatus(rs.getString("STATUS"));
        a.setRemark(rs.getString("REMARK"));
        a.setCreatedAt(AppUtil.toLocalDateTime(rs.getTimestamp("CREATED_AT")));
        a.setStudentName(rs.getString("STUDENT_NAME"));
        a.setRegistrationNo(rs.getString("REGISTRATION_NO"));
        a.setCourseCode(rs.getString("COURSE_CODE"));
        a.setCourseName(rs.getString("COURSE_NAME"));
        return a;
    }
}
