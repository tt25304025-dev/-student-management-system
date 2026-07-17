package com.thushan.studentmanagement.dao.impl;

import com.thushan.studentmanagement.dao.CourseDAO;
import com.thushan.studentmanagement.exception.DatabaseException;
import com.thushan.studentmanagement.model.Course;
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

public class CourseDAOImpl implements CourseDAO {

    private static final Logger LOGGER = LoggerFactory.getLogger(CourseDAOImpl.class);

    private static final String BASE_SELECT =
            "SELECT COURSE_ID, COURSE_CODE, COURSE_NAME, DESCRIPTION, DURATION_MONTHS, "
                    + "COURSE_FEE, STATUS, CREATED_AT FROM SMS_COURSES";

    @Override
    public List<Course> findAll() {
        List<Course> list = new ArrayList<>();
        String sql = BASE_SELECT + " ORDER BY COURSE_ID DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            LOGGER.error("Error listing courses", e);
            throw new DatabaseException("コース一覧を読み込めません", e);
        }
    }

    @Override
    public List<Course> findActive() {
        List<Course> list = new ArrayList<>();
        String sql = BASE_SELECT + " WHERE STATUS = 'ACTIVE' ORDER BY COURSE_NAME";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            LOGGER.error("Error listing active courses", e);
            throw new DatabaseException("コース一覧を読み込めません", e);
        }
    }

    @Override
    public List<Course> search(String keyword) {
        List<Course> list = new ArrayList<>();
        String sql = BASE_SELECT
                + " WHERE UPPER(COURSE_CODE) LIKE ? OR UPPER(COURSE_NAME) LIKE ? "
                + "ORDER BY COURSE_ID DESC";
        String like = "%" + (keyword == null ? "" : keyword.trim().toUpperCase()) + "%";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, like);
            ps.setString(2, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            LOGGER.error("Error searching courses", e);
            throw new DatabaseException("コースを検索できません", e);
        }
    }

    @Override
    public Optional<Course> findById(Long id) {
        String sql = BASE_SELECT + " WHERE COURSE_ID = ?";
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
            LOGGER.error("Error finding course {}", id, e);
            throw new DatabaseException("コース情報を読み込めません", e);
        }
    }

    @Override
    public boolean existsByCourseCode(String courseCode, Long excludeId) {
        String sql = "SELECT COUNT(*) FROM SMS_COURSES WHERE UPPER(COURSE_CODE) = UPPER(?)"
                + (excludeId != null ? " AND COURSE_ID <> ?" : "");
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, courseCode);
            if (excludeId != null) {
                ps.setLong(2, excludeId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            LOGGER.error("Error checking course code", e);
            throw new DatabaseException("コースコードを確認できません", e);
        }
    }

    @Override
    public Long insert(Course course) {
        String sql = "INSERT INTO SMS_COURSES (COURSE_ID, COURSE_CODE, COURSE_NAME, DESCRIPTION, "
                + "DURATION_MONTHS, COURSE_FEE, STATUS) "
                + "VALUES (SMS_COURSE_SEQ.NEXTVAL, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, new String[]{"COURSE_ID"})) {
            bindCourse(ps, course);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
            return null;
        } catch (SQLException e) {
            LOGGER.error("Error inserting course", e);
            throw new DatabaseException("コースを保存できません", e);
        }
    }

    @Override
    public void update(Course course) {
        String sql = "UPDATE SMS_COURSES SET COURSE_CODE=?, COURSE_NAME=?, DESCRIPTION=?, "
                + "DURATION_MONTHS=?, COURSE_FEE=?, STATUS=? WHERE COURSE_ID=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindCourse(ps, course);
            ps.setLong(7, course.getCourseId());
            ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.error("Error updating course {}", course.getCourseId(), e);
            throw new DatabaseException("コースを更新できません", e);
        }
    }

    @Override
    public void delete(Long id) {
        String sql = "DELETE FROM SMS_COURSES WHERE COURSE_ID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.error("Error deleting course {}", id, e);
            throw new DatabaseException(
                    "コースを削除できません。履修または成績データが関連している可能性があります。", e);
        }
    }

    private void bindCourse(PreparedStatement ps, Course course) throws SQLException {
        ps.setString(1, course.getCourseCode());
        ps.setString(2, course.getCourseName());
        ps.setString(3, course.getDescription());
        ps.setInt(4, course.getDurationMonths());
        ps.setBigDecimal(5, course.getCourseFee());
        ps.setString(6, course.getStatus());
    }

    private Course mapRow(ResultSet rs) throws SQLException {
        Course c = new Course();
        c.setCourseId(rs.getLong("COURSE_ID"));
        c.setCourseCode(rs.getString("COURSE_CODE"));
        c.setCourseName(rs.getString("COURSE_NAME"));
        c.setDescription(rs.getString("DESCRIPTION"));
        c.setDurationMonths(rs.getInt("DURATION_MONTHS"));
        c.setCourseFee(rs.getBigDecimal("COURSE_FEE"));
        c.setStatus(rs.getString("STATUS"));
        c.setCreatedAt(AppUtil.toLocalDateTime(rs.getTimestamp("CREATED_AT")));
        return c;
    }
}
