package com.thushan.studentmanagement.util;

import java.math.BigDecimal;
import java.util.regex.Pattern;

public final class ValidationUtil {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^[0-9+]{7,15}$");

    private ValidationUtil() {
    }

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidPhone(String phone) {
        return phone != null && PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    public static boolean isValidMarks(BigDecimal marks) {
        if (marks == null) {
            return false;
        }
        return marks.compareTo(BigDecimal.ZERO) >= 0
                && marks.compareTo(new BigDecimal("100")) <= 0;
    }

    /**
     * Grade logic: A 75-100, B 65-74, C 55-64, S 40-54, F 0-39.
     */
    public static String calculateGrade(BigDecimal marks) {
        if (marks == null) {
            throw new IllegalArgumentException("Marks cannot be null");
        }
        double value = marks.doubleValue();
        if (value >= 75) {
            return "A";
        } else if (value >= 65) {
            return "B";
        } else if (value >= 55) {
            return "C";
        } else if (value >= 40) {
            return "S";
        } else {
            return "F";
        }
    }

    public static String trim(String value) {
        return value == null ? null : value.trim();
    }
}
