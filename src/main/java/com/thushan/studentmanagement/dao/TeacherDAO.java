package com.thushan.studentmanagement.dao;

import com.thushan.studentmanagement.model.Teacher;

import java.util.List;
import java.util.Optional;

public interface TeacherDAO {
    List<Teacher> findAll();

    List<Teacher> search(String keyword);

    Optional<Teacher> findById(Long id);

    boolean existsByEmployeeNo(String employeeNo, Long excludeId);

    boolean existsByEmail(String email, Long excludeId);

    Long insert(Teacher teacher);

    void update(Teacher teacher);

    void delete(Long id);
}
