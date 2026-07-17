package com.thushan.studentmanagement.dao;

import com.thushan.studentmanagement.model.Enrollment;

import java.util.List;
import java.util.Optional;

public interface EnrollmentDAO {
    List<Enrollment> findAll();

    List<Enrollment> filter(Long courseId, String academicYear);

    Optional<Enrollment> findById(Long id);

    boolean existsActiveEnrollment(Long studentId, Long courseId, Long excludeId);

    List<Enrollment> findByCourseId(Long courseId);

    Long insert(Enrollment enrollment);

    void update(Enrollment enrollment);

    void delete(Long id);
}
