package com.thushan.studentmanagement.dao;

import com.thushan.studentmanagement.model.Student;

import java.util.List;
import java.util.Optional;

public interface StudentDAO {
    List<Student> findAll();

    List<Student> search(String name, String registrationNo, String status);

    Optional<Student> findById(Long id);

    boolean existsByRegistrationNo(String registrationNo, Long excludeId);

    boolean existsByEmail(String email, Long excludeId);

    Long insert(Student student);

    void update(Student student);

    void delete(Long id);

    List<Student> findRecent(int limit);
}
