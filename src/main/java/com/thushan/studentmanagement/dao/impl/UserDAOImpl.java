package com.thushan.studentmanagement.dao.impl;

import com.thushan.studentmanagement.dao.UserDAO;
import com.thushan.studentmanagement.exception.DatabaseException;
import com.thushan.studentmanagement.model.User;
import com.thushan.studentmanagement.util.AppUtil;
import com.thushan.studentmanagement.util.DBConnection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class UserDAOImpl implements UserDAO {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserDAOImpl.class);

    private static final String FIND_BY_EMAIL =
            "SELECT USER_ID, EMAIL, PASSWORD_HASH, FULL_NAME, ROLE, STATUS, CREATED_AT "
                    + "FROM SMS_USERS WHERE LOWER(EMAIL) = LOWER(?)";

    @Override
    public Optional<User> findByEmail(String email) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_EMAIL)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            LOGGER.error("Error finding user by email", e);
            throw new DatabaseException("ユーザー情報を取得できません", e);
        }
    }

    private User mapRow(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getLong("USER_ID"));
        user.setEmail(rs.getString("EMAIL"));
        user.setPasswordHash(rs.getString("PASSWORD_HASH"));
        user.setFullName(rs.getString("FULL_NAME"));
        user.setRole(rs.getString("ROLE"));
        user.setStatus(rs.getString("STATUS"));
        user.setCreatedAt(AppUtil.toLocalDateTime(rs.getTimestamp("CREATED_AT")));
        return user;
    }
}
