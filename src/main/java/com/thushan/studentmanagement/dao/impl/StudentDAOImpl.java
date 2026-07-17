package com.thushan.studentmanagement.dao.impl;

import com.thushan.studentmanagement.dao.StudentDAO;
import com.thushan.studentmanagement.exception.DatabaseException;
import com.thushan.studentmanagement.model.Student;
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

public class StudentDAOImpl implements StudentDAO {

    private static final Logger LOGGER = LoggerFactory.getLogger(StudentDAOImpl.class);

    private static final String BASE_SELECT =
            "SELECT STUDENT_ID, REGISTRATION_NO, FIRST_NAME, LAST_NAME, DATE_OF_BIRTH, GENDER, "
                    + "EMAIL, PHONE, ADDRESS, ENROLLMENT_DATE, STATUS, CREATED_AT FROM SMS_STUDENTS";

    @Override
    public List<Student> findAll() {
        List<Student> list = new ArrayList<>();
        String sql = BASE_SELECT + " ORDER BY STUDENT_ID DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            LOGGER.error("Error listing students", e);
            throw new DatabaseException("学生一覧を読み込めません", e);
        }
    }

    @Override
    public List<Student> search(String name, String registrationNo, String status) {
        List<Student> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(BASE_SELECT + " WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (name != null && !name.isBlank()) {
            sql.append(" AND (UPPER(FIRST_NAME) LIKE ? OR UPPER(LAST_NAME) LIKE ?)");
            String like = "%" + name.trim().toUpperCase() + "%";
            params.add(like);
            params.add(like);
        }
        if (registrationNo != null && !registrationNo.isBlank()) {
            sql.append(" AND UPPER(REGISTRATION_NO) LIKE ?");
            params.add("%" + registrationNo.trim().toUpperCase() + "%");
        }
        if (status != null && !status.isBlank()) {
            sql.append(" AND STATUS = ?");
            params.add(status.trim().toUpperCase());
        }
        sql.append(" ORDER BY STUDENT_ID DESC");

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
            LOGGER.error("Error searching students", e);
            throw new DatabaseException("学生を検索できません", e);
        }
    }

    @Override
    public Optional<Student> findById(Long id) {
        String sql = BASE_SELECT + " WHERE STUDENT_ID = ?";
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
            LOGGER.error("Error finding student {}", id, e);
            throw new DatabaseException("学生情報を読み込めません", e);
        }
    }

    @Override
    public boolean existsByRegistrationNo(String registrationNo, Long excludeId) {
        String sql = "SELECT COUNT(*) FROM SMS_STUDENTS WHERE UPPER(REGISTRATION_NO) = UPPER(?)"
                + (excludeId != null ? " AND STUDENT_ID <> ?" : "");
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, registrationNo);
            if (excludeId != null) {
                ps.setLong(2, excludeId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            LOGGER.error("Error checking registration number", e);
            throw new DatabaseException("学籍番号を確認できません", e);
        }
    }

    @Override
    public boolean existsByEmail(String email, Long excludeId) {
        String sql = "SELECT COUNT(*) FROM SMS_STUDENTS WHERE LOWER(EMAIL) = LOWER(?)"
                + (excludeId != null ? " AND STUDENT_ID <> ?" : "");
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
            LOGGER.error("Error checking student email", e);
            throw new DatabaseException("メールアドレスを確認できません", e);
        }
    }

    @Override
    public Long insert(Student student) {
        String sql = "INSERT INTO SMS_STUDENTS (STUDENT_ID, REGISTRATION_NO, FIRST_NAME, LAST_NAME, "
                + "DATE_OF_BIRTH, GENDER, EMAIL, PHONE, ADDRESS, ENROLLMENT_DATE, STATUS) "
                + "VALUES (SMS_STUDENT_SEQ.NEXTVAL, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, new String[]{"STUDENT_ID"})) {
            bindStudent(ps, student);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
            return null;
        } catch (SQLException e) {
            LOGGER.error("Error inserting student", e);
            throw new DatabaseException("学生を保存できません", e);
        }
    }

    @Override
    public void update(Student student) {
        String sql = "UPDATE SMS_STUDENTS SET REGISTRATION_NO=?, FIRST_NAME=?, LAST_NAME=?, "
                + "DATE_OF_BIRTH=?, GENDER=?, EMAIL=?, PHONE=?, ADDRESS=?, ENROLLMENT_DATE=?, STATUS=? "
                + "WHERE STUDENT_ID=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindStudent(ps, student);
            ps.setLong(11, student.getStudentId());
            ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.error("Error updating student {}", student.getStudentId(), e);
            throw new DatabaseException("学生を更新できません", e);
        }
    }

    @Override
    public void delete(Long id) {
        String sql = "DELETE FROM SMS_STUDENTS WHERE STUDENT_ID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.error("Error deleting student {}", id, e);
            throw new DatabaseException(
                    "学生を削除できません。履修・出席・成績データが関連している可能性があります。", e);
        }
    }

    @Override
    public List<Student> findRecent(int limit) {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT * FROM (" + BASE_SELECT + " ORDER BY CREATED_AT DESC) WHERE ROWNUM <= ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            LOGGER.error("Error loading recent students", e);
            throw new DatabaseException("最近の学生を読み込めません", e);
        }
    }

    private void bindStudent(PreparedStatement ps, Student student) throws SQLException {
        ps.setString(1, student.getRegistrationNo());
        ps.setString(2, student.getFirstName());
        ps.setString(3, student.getLastName());
        ps.setDate(4, AppUtil.toSqlDate(student.getDateOfBirth()));
        ps.setString(5, student.getGender());
        ps.setString(6, student.getEmail());
        ps.setString(7, student.getPhone());
        ps.setString(8, student.getAddress());
        ps.setDate(9, AppUtil.toSqlDate(student.getEnrollmentDate()));
        ps.setString(10, student.getStatus());
    }

    private Student mapRow(ResultSet rs) throws SQLException {
        Student s = new Student();
        s.setStudentId(rs.getLong("STUDENT_ID"));
        s.setRegistrationNo(rs.getString("REGISTRATION_NO"));
        s.setFirstName(rs.getString("FIRST_NAME"));
        s.setLastName(rs.getString("LAST_NAME"));
        s.setDateOfBirth(AppUtil.toLocalDate(rs.getDate("DATE_OF_BIRTH")));
        s.setGender(rs.getString("GENDER"));
        s.setEmail(rs.getString("EMAIL"));
        s.setPhone(rs.getString("PHONE"));
        s.setAddress(rs.getString("ADDRESS"));
        s.setEnrollmentDate(AppUtil.toLocalDate(rs.getDate("ENROLLMENT_DATE")));
        s.setStatus(rs.getString("STATUS"));
        s.setCreatedAt(AppUtil.toLocalDateTime(rs.getTimestamp("CREATED_AT")));
        return s;
    }
}
