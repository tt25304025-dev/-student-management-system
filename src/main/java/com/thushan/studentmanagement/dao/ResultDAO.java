package com.thushan.studentmanagement.dao;

import com.thushan.studentmanagement.model.ExaminationResult;

import java.util.List;
import java.util.Optional;

public interface ResultDAO {
    List<ExaminationResult> findAll();

    List<ExaminationResult> filter(Long studentId, Long courseId);

    Optional<ExaminationResult> findById(Long id);

    Long insert(ExaminationResult result);

    void update(ExaminationResult result);

    void delete(Long id);
}
