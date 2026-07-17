package com.thushan.studentmanagement.dao;

import com.thushan.studentmanagement.model.User;

import java.util.Optional;

public interface UserDAO {
    Optional<User> findByEmail(String email);
}
