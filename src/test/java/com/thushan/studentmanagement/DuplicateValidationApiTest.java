package com.thushan.studentmanagement;

import com.thushan.studentmanagement.model.Attendance;
import com.thushan.studentmanagement.model.Enrollment;
import com.thushan.studentmanagement.service.AttendanceService;
import com.thushan.studentmanagement.service.EnrollmentService;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DuplicateValidationApiTest {

    @Test
    void enrollmentValidation_requiresStudentAndCourse() {
        EnrollmentService service = new EnrollmentService();
        Enrollment enrollment = new Enrollment();
        enrollment.setEnrollmentDate(LocalDate.now());
        enrollment.setAcademicYear("2024/2025");
        enrollment.setStatus("ENROLLED");

        Exception ex = assertThrows(Exception.class, () -> service.addEnrollment(enrollment));
        assertTrue(ex.getMessage() != null && !ex.getMessage().isBlank());
    }

    @Test
    void attendanceValidation_requiresStudentCourseAndDate() {
        AttendanceService service = new AttendanceService();
        Attendance attendance = new Attendance();
        attendance.setStatus("PRESENT");

        Exception ex = assertThrows(Exception.class, () -> service.saveAttendance(attendance));
        assertTrue(ex.getMessage() != null && !ex.getMessage().isBlank());
    }
}
