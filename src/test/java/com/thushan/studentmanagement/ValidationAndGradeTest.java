package com.thushan.studentmanagement;

import com.thushan.studentmanagement.exception.ValidationException;
import com.thushan.studentmanagement.model.Student;
import com.thushan.studentmanagement.service.AuthService;
import com.thushan.studentmanagement.service.StudentService;
import com.thushan.studentmanagement.util.PasswordUtil;
import com.thushan.studentmanagement.util.ValidationUtil;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ValidationAndGradeTest {

    @Test
    void calculateGrade_returnsExpectedLetters() {
        assertEquals("A", ValidationUtil.calculateGrade(new BigDecimal("75")));
        assertEquals("A", ValidationUtil.calculateGrade(new BigDecimal("100")));
        assertEquals("B", ValidationUtil.calculateGrade(new BigDecimal("65")));
        assertEquals("C", ValidationUtil.calculateGrade(new BigDecimal("55")));
        assertEquals("S", ValidationUtil.calculateGrade(new BigDecimal("40")));
        assertEquals("F", ValidationUtil.calculateGrade(new BigDecimal("39")));
        assertEquals("F", ValidationUtil.calculateGrade(new BigDecimal("0")));
    }

    @Test
    void isValidMarks_rejectsOutOfRange() {
        assertTrue(ValidationUtil.isValidMarks(new BigDecimal("50")));
        assertFalse(ValidationUtil.isValidMarks(new BigDecimal("-1")));
        assertFalse(ValidationUtil.isValidMarks(new BigDecimal("101")));
        assertFalse(ValidationUtil.isValidMarks(null));
    }

    @Test
    void emailAndPhoneValidation() {
        assertTrue(ValidationUtil.isValidEmail("admin@college.com"));
        assertFalse(ValidationUtil.isValidEmail("bad-email"));
        assertTrue(ValidationUtil.isValidPhone("0712345678"));
        assertFalse(ValidationUtil.isValidPhone("abc"));
    }

    @Test
    void passwordHashAndCheck() {
        String hash = PasswordUtil.hashPassword("Admin@123");
        assertTrue(PasswordUtil.checkPassword("Admin@123", hash));
        assertFalse(PasswordUtil.checkPassword("WrongPass", hash));
    }

    @Test
    void studentValidation_requiresRequiredFields() {
        StudentService service = new StudentService();
        Student student = new Student();
        assertThrows(ValidationException.class, () -> service.validate(student, null));
    }

    @Test
    void studentValidation_rejectsInvalidEmail() {
        StudentService service = new StudentService();
        Student student = validStudent();
        student.setEmail("not-an-email");
        assertThrows(ValidationException.class, () -> service.validate(student, null));
    }

    @Test
    void loginValidation_requiresEmailAndPassword() {
        AuthService authService = new AuthService();
        assertThrows(ValidationException.class, () -> authService.login("", ""));
        assertThrows(ValidationException.class, () -> authService.login("admin@college.com", ""));
    }

    private Student validStudent() {
        Student student = new Student();
        student.setRegistrationNo("STUTEST001");
        student.setFirstName("Test");
        student.setLastName("Student");
        student.setDateOfBirth(LocalDate.of(2002, 1, 1));
        student.setGender("MALE");
        student.setEmail("test.student@college.com");
        student.setPhone("0719999999");
        student.setAddress("Colombo");
        student.setEnrollmentDate(LocalDate.now());
        student.setStatus("ACTIVE");
        return student;
    }
}
