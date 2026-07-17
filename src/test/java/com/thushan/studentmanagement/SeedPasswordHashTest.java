package com.thushan.studentmanagement;

import com.thushan.studentmanagement.util.PasswordUtil;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class SeedPasswordHashTest {

    // same hashes used in database.sql sample users
    private static final String ADMIN_HASH =
            "$2a$10$cjcvCiqC8eAKXoQP6O3dw.gqLEFLmFMG9k5S8O6O9cZPuxaL5cRQq";
    private static final String STAFF_HASH =
            "$2a$10$hw56xbCfcubsXQn3rb33VOoNjWFqp6wg2uYKNvC6nXJx8YBWn0XoG";

    @Test
    void adminSeedHashMatchesPassword() {
        assertTrue(PasswordUtil.checkPassword("Admin@123", ADMIN_HASH));
    }

    @Test
    void staffSeedHashMatchesPassword() {
        assertTrue(PasswordUtil.checkPassword("Staff@123", STAFF_HASH));
    }
}
