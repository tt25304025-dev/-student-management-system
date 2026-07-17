package com.thushan.studentmanagement.dao;

import com.thushan.studentmanagement.model.Course;

import java.util.List;
import java.util.Optional;

public interface CourseDAO {
    List<Course> findAll();

    List<Course> findActive();

    List<Course> search(String keyword);

    Optional<Course> findById(Long id);

    boolean existsByCourseCode(String courseCode, Long excludeId);

    Long insert(Course course);

    void update(Course course);

    void delete(Long id);
}
