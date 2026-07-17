package com.thushan.studentmanagement.service;

import com.thushan.studentmanagement.dao.CourseDAO;
import com.thushan.studentmanagement.dao.impl.CourseDAOImpl;
import com.thushan.studentmanagement.exception.DuplicateRecordException;
import com.thushan.studentmanagement.exception.RecordNotFoundException;
import com.thushan.studentmanagement.exception.ValidationException;
import com.thushan.studentmanagement.model.Course;
import com.thushan.studentmanagement.util.ValidationUtil;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

public class CourseService {

    private static final Set<String> VALID_STATUS = Set.of("ACTIVE", "INACTIVE");

    private final CourseDAO courseDAO = new CourseDAOImpl();

    public List<Course> getAllCourses() {
        return courseDAO.findAll();
    }

    public List<Course> getActiveCourses() {
        return courseDAO.findActive();
    }

    public List<Course> searchCourses(String keyword) {
        if (ValidationUtil.isBlank(keyword)) {
            return courseDAO.findAll();
        }
        return courseDAO.search(keyword);
    }

    public Course getCourse(Long id) throws RecordNotFoundException {
        return courseDAO.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("コースが見つかりません"));
    }

    public void addCourse(Course course) throws ValidationException, DuplicateRecordException {
        validate(course, null);
        courseDAO.insert(course);
    }

    public void updateCourse(Course course)
            throws ValidationException, DuplicateRecordException, RecordNotFoundException {
        if (course.getCourseId() == null) {
            throw new ValidationException("更新にはコースIDが必要です");
        }
        getCourse(course.getCourseId());
        validate(course, course.getCourseId());
        courseDAO.update(course);
    }

    public void deleteCourse(Long id) throws RecordNotFoundException {
        getCourse(id);
        courseDAO.delete(id);
    }

    private void validate(Course course, Long excludeId)
            throws ValidationException, DuplicateRecordException {
        if (ValidationUtil.isBlank(course.getCourseCode())) {
            throw new ValidationException("コースコードは必須です");
        }
        if (ValidationUtil.isBlank(course.getCourseName())) {
            throw new ValidationException("コース名は必須です");
        }
        if (course.getDurationMonths() == null || course.getDurationMonths() <= 0) {
            throw new ValidationException("期間は1以上で入力してください");
        }
        if (course.getCourseFee() == null || course.getCourseFee().compareTo(BigDecimal.ZERO) < 0) {
            throw new ValidationException("受講料は0以上で入力してください");
        }
        if (ValidationUtil.isBlank(course.getStatus()) || !VALID_STATUS.contains(course.getStatus())) {
            throw new ValidationException("状態は ACTIVE または INACTIVE を選択してください");
        }

        course.setCourseCode(ValidationUtil.trim(course.getCourseCode()).toUpperCase());
        course.setCourseName(ValidationUtil.trim(course.getCourseName()));
        if (course.getDescription() != null) {
            course.setDescription(ValidationUtil.trim(course.getDescription()));
        }

        if (courseDAO.existsByCourseCode(course.getCourseCode(), excludeId)) {
            throw new DuplicateRecordException("このコースコードは既に登録されています");
        }
    }
}
