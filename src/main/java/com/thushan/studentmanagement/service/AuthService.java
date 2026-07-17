package com.thushan.studentmanagement.service;

import com.thushan.studentmanagement.dao.UserDAO;
import com.thushan.studentmanagement.dao.impl.UserDAOImpl;
import com.thushan.studentmanagement.exception.ValidationException;
import com.thushan.studentmanagement.model.User;
import com.thushan.studentmanagement.util.PasswordUtil;
import com.thushan.studentmanagement.util.ValidationUtil;

import java.util.Optional;

public class AuthService {

    private final UserDAO userDAO = new UserDAOImpl();

    public User login(String email, String password) throws ValidationException {
        if (ValidationUtil.isBlank(email) || ValidationUtil.isBlank(password)) {
            throw new ValidationException("メールアドレスとパスワードを入力してください");
        }
        if (!ValidationUtil.isValidEmail(email)) {
            throw new ValidationException("正しいメールアドレスを入力してください");
        }

        Optional<User> optionalUser = userDAO.findByEmail(email.trim());
        if (optionalUser.isEmpty()) {
            throw new ValidationException("メールアドレスまたはパスワードが正しくありません");
        }

        User user = optionalUser.get();
        if (!"ACTIVE".equalsIgnoreCase(user.getStatus())) {
            throw new ValidationException("このアカウントは無効です。管理者に連絡してください。");
        }

        if (!PasswordUtil.checkPassword(password, user.getPasswordHash())) {
            throw new ValidationException("メールアドレスまたはパスワードが正しくありません");
        }

        // clear hash before putting user in session
        user.setPasswordHash(null);
        return user;
    }
}
