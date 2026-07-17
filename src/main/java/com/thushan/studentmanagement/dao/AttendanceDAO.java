package com.thushan.studentmanagement.dao;

import com.thushan.studentmanagement.model.Attendance;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AttendanceDAO {
    List<Attendance> findHistory(Long studentId, Long courseId, LocalDate date);

    Optional<Attendance> findById(Long id);

    boolean exists(Long studentId, Long courseId, LocalDate date, Long excludeId);

    Long insert(Attendance attendance);

    void update(Attendance attendance);

    void delete(Long id);

    int countToday();
}
