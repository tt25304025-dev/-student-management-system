package com.thushan.studentmanagement.dao.impl;

import com.thushan.studentmanagement.dao.ResultDAO;
import com.thushan.studentmanagement.exception.DatabaseException;
import com.thushan.studentmanagement.model.ExaminationResult;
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

public class ResultDAOImpl implements ResultDAO {

    private static final Logger LOGGER = LoggerFactory.getLogger(ResultDAOImpl.class);

    private static final String BASE_SELECT =
            "SELECT r.RESULT_ID, r.STUDENT_ID, r.COURSE_ID, r.SUBJECT_NAME, r.EXAM_NAME, "
                    + "r.MARKS, r.GRADE, r.EXAM_DATE, r.REMARK, r.CREATED_AT, "
                    + "s.LAST_NAME || ' ' || s.FIRST_NAME AS STUDENT_NAME, s.REGISTRATION_NO, "
                    + "c.COURSE_CODE, c.COURSE_NAME "
                    + "FROM SMS_RESULTS r "
                    + "JOIN SMS_STUDENTS s ON r.STUDENT_ID = s.STUDENT_ID "
                    + "JOIN SMS_COURSES c ON r.COURSE_ID = c.COURSE_ID";

    @Override
    public List<ExaminationResult> findAll() {
        return filter(null, null);
    }

    @Override
    public List<ExaminationResult> filter(Long studentId, Long courseId) {
        List<ExaminationResult> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(BASE_SELECT + " WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (studentId != null) {
            sql.append(" AND r.STUDENT_ID = ?");
            params.add(studentId);
        }
        if (courseId != null) {
            sql.append(" AND r.COURSE_ID = ?");
            params.add(courseId);
        }
        sql.append(" ORDER BY r.EXAM_DATE DESC, r.RESULT_ID DESC");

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
            LOGGER.error("Error filtering results", e);
            throw new DatabaseException("成績一覧を読み込めません", e);
        }
    }

    @Override
    public Optional<ExaminationResult> findById(Long id) {
        String sql = BASE_SELECT + " WHERE r.RESULT_ID = ?";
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
            LOGGER.error("Error finding result {}", id, e);
            throw new DatabaseException("成績情報を読み込めません", e);
        }
    }

    @Override
    public Long insert(ExaminationResult result) {
        String sql = "INSERT INTO SMS_RESULTS (RESULT_ID, STUDENT_ID, COURSE_ID, SUBJECT_NAME, "
                + "EXAM_NAME, MARKS, GRADE, EXAM_DATE, REMARK) "
                + "VALUES (SMS_RESULT_SEQ.NEXTVAL, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, new String[]{"RESULT_ID"})) {
            bindResult(ps, result);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
            return null;
        } catch (SQLException e) {
            LOGGER.error("Error inserting result", e);
            throw new DatabaseException("成績を保存できません", e);
        }
    }

    @Override
    public void update(ExaminationResult result) {
        String sql = "UPDATE SMS_RESULTS SET STUDENT_ID=?, COURSE_ID=?, SUBJECT_NAME=?, EXAM_NAME=?, "
                + "MARKS=?, GRADE=?, EXAM_DATE=?, REMARK=? WHERE RESULT_ID=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindResult(ps, result);
            ps.setLong(9, result.getResultId());
            ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.error("Error updating result {}", result.getResultId(), e);
            throw new DatabaseException("成績を更新できません", e);
        }
    }

    @Override
    public void delete(Long id) {
        String sql = "DELETE FROM SMS_RESULTS WHERE RESULT_ID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.error("Error deleting result {}", id, e);
            throw new DatabaseException("成績を削除できません", e);
        }
    }

    private void bindResult(PreparedStatement ps, ExaminationResult result) throws SQLException {
        ps.setLong(1, result.getStudentId());
        ps.setLong(2, result.getCourseId());
        ps.setString(3, result.getSubjectName());
        ps.setString(4, result.getExamName());
        ps.setBigDecimal(5, result.getMarks());
        ps.setString(6, result.getGrade());
        ps.setDate(7, AppUtil.toSqlDate(result.getExamDate()));
        ps.setString(8, result.getRemark());
    }

    private ExaminationResult mapRow(ResultSet rs) throws SQLException {
        ExaminationResult r = new ExaminationResult();
        r.setResultId(rs.getLong("RESULT_ID"));
        r.setStudentId(rs.getLong("STUDENT_ID"));
        r.setCourseId(rs.getLong("COURSE_ID"));
        r.setSubjectName(rs.getString("SUBJECT_NAME"));
        r.setExamName(rs.getString("EXAM_NAME"));
        r.setMarks(rs.getBigDecimal("MARKS"));
        r.setGrade(rs.getString("GRADE"));
        r.setExamDate(AppUtil.toLocalDate(rs.getDate("EXAM_DATE")));
        r.setRemark(rs.getString("REMARK"));
        r.setCreatedAt(AppUtil.toLocalDateTime(rs.getTimestamp("CREATED_AT")));
        r.setStudentName(rs.getString("STUDENT_NAME"));
        r.setRegistrationNo(rs.getString("REGISTRATION_NO"));
        r.setCourseCode(rs.getString("COURSE_CODE"));
        r.setCourseName(rs.getString("COURSE_NAME"));
        return r;
    }
}
