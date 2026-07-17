package com.thushan.studentmanagement.dao.impl;

import com.thushan.studentmanagement.dao.TeacherDAO;
import com.thushan.studentmanagement.exception.DatabaseException;
import com.thushan.studentmanagement.model.Teacher;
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

public class TeacherDAOImpl implements TeacherDAO {

    private static final Logger LOGGER = LoggerFactory.getLogger(TeacherDAOImpl.class);

    private static final String BASE_SELECT =
            "SELECT TEACHER_ID, EMPLOYEE_NO, FIRST_NAME, LAST_NAME, EMAIL, PHONE, "
                    + "SPECIALIZATION, HIRE_DATE, STATUS, CREATED_AT FROM SMS_TEACHERS";

    @Override
    public List<Teacher> findAll() {
        List<Teacher> list = new ArrayList<>();
        String sql = BASE_SELECT + " ORDER BY TEACHER_ID DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            LOGGER.error("Error listing teachers", e);
            throw new DatabaseException("教員一覧を読み込めません", e);
        }
    }

    @Override
    public List<Teacher> search(String keyword) {
        List<Teacher> list = new ArrayList<>();
        String sql = BASE_SELECT
                + " WHERE UPPER(FIRST_NAME) LIKE ? OR UPPER(LAST_NAME) LIKE ? "
                + "OR UPPER(EMPLOYEE_NO) LIKE ? OR UPPER(EMAIL) LIKE ? "
                + "OR UPPER(SPECIALIZATION) LIKE ? ORDER BY TEACHER_ID DESC";
        String like = "%" + (keyword == null ? "" : keyword.trim().toUpperCase()) + "%";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 1; i <= 5; i++) {
                ps.setString(i, like);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            LOGGER.error("Error searching teachers", e);
            throw new DatabaseException("教員を検索できません", e);
        }
    }

    @Override
    public Optional<Teacher> findById(Long id) {
        String sql = BASE_SELECT + " WHERE TEACHER_ID = ?";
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
            LOGGER.error("Error finding teacher {}", id, e);
            throw new DatabaseException("教員情報を読み込めません", e);
        }
    }

    @Override
    public boolean existsByEmployeeNo(String employeeNo, Long excludeId) {
        String sql = "SELECT COUNT(*) FROM SMS_TEACHERS WHERE UPPER(EMPLOYEE_NO) = UPPER(?)"
                + (excludeId != null ? " AND TEACHER_ID <> ?" : "");
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, employeeNo);
            if (excludeId != null) {
                ps.setLong(2, excludeId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            LOGGER.error("Error checking employee number", e);
            throw new DatabaseException("社員番号を確認できません", e);
        }
    }

    @Override
    public boolean existsByEmail(String email, Long excludeId) {
        String sql = "SELECT COUNT(*) FROM SMS_TEACHERS WHERE LOWER(EMAIL) = LOWER(?)"
                + (excludeId != null ? " AND TEACHER_ID <> ?" : "");
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            if (excludeId != null) {
                ps.setLong(2, excludeId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            LOGGER.error("Error checking teacher email", e);
            throw new DatabaseException("メールアドレスを確認できません", e);
        }
    }

    @Override
    public Long insert(Teacher teacher) {
        String sql = "INSERT INTO SMS_TEACHERS (TEACHER_ID, EMPLOYEE_NO, FIRST_NAME, LAST_NAME, "
                + "EMAIL, PHONE, SPECIALIZATION, HIRE_DATE, STATUS) "
                + "VALUES (SMS_TEACHER_SEQ.NEXTVAL, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, new String[]{"TEACHER_ID"})) {
            bindTeacher(ps, teacher);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
            return null;
        } catch (SQLException e) {
            LOGGER.error("Error inserting teacher", e);
            throw new DatabaseException("教員を保存できません", e);
        }
    }

    @Override
    public void update(Teacher teacher) {
        String sql = "UPDATE SMS_TEACHERS SET EMPLOYEE_NO=?, FIRST_NAME=?, LAST_NAME=?, EMAIL=?, "
                + "PHONE=?, SPECIALIZATION=?, HIRE_DATE=?, STATUS=? WHERE TEACHER_ID=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindTeacher(ps, teacher);
            ps.setLong(9, teacher.getTeacherId());
            ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.error("Error updating teacher {}", teacher.getTeacherId(), e);
            throw new DatabaseException("教員を更新できません", e);
        }
    }

    @Override
    public void delete(Long id) {
        String sql = "DELETE FROM SMS_TEACHERS WHERE TEACHER_ID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.error("Error deleting teacher {}", id, e);
            throw new DatabaseException("教員を削除できません", e);
        }
    }

    private void bindTeacher(PreparedStatement ps, Teacher teacher) throws SQLException {
        ps.setString(1, teacher.getEmployeeNo());
        ps.setString(2, teacher.getFirstName());
        ps.setString(3, teacher.getLastName());
        ps.setString(4, teacher.getEmail());
        ps.setString(5, teacher.getPhone());
        ps.setString(6, teacher.getSpecialization());
        ps.setDate(7, AppUtil.toSqlDate(teacher.getHireDate()));
        ps.setString(8, teacher.getStatus());
    }

    private Teacher mapRow(ResultSet rs) throws SQLException {
        Teacher t = new Teacher();
        t.setTeacherId(rs.getLong("TEACHER_ID"));
        t.setEmployeeNo(rs.getString("EMPLOYEE_NO"));
        t.setFirstName(rs.getString("FIRST_NAME"));
        t.setLastName(rs.getString("LAST_NAME"));
        t.setEmail(rs.getString("EMAIL"));
        t.setPhone(rs.getString("PHONE"));
        t.setSpecialization(rs.getString("SPECIALIZATION"));
        t.setHireDate(AppUtil.toLocalDate(rs.getDate("HIRE_DATE")));
        t.setStatus(rs.getString("STATUS"));
        t.setCreatedAt(AppUtil.toLocalDateTime(rs.getTimestamp("CREATED_AT")));
        return t;
    }
}
