package com.thushan.studentmanagement.service;

import com.thushan.studentmanagement.dao.EnrollmentDAO;
import com.thushan.studentmanagement.dao.impl.EnrollmentDAOImpl;
import com.thushan.studentmanagement.exception.DuplicateRecordException;
import com.thushan.studentmanagement.exception.RecordNotFoundException;
import com.thushan.studentmanagement.exception.ValidationException;
import com.thushan.studentmanagement.model.Enrollment;
import com.thushan.studentmanagement.util.ValidationUtil;

import java.util.List;
import java.util.Set;

public class EnrollmentService {

    private static final Set<String> VALID_STATUS = Set.of("ENROLLED", "COMPLETED", "CANCELLED");

    private final EnrollmentDAO enrollmentDAO = new EnrollmentDAOImpl();

    public List<Enrollment> getAllEnrollments() {
        return enrollmentDAO.findAll();
    }

    public List<Enrollment> filterEnrollments(Long courseId, String academicYear) {
        return enrollmentDAO.filter(courseId, academicYear);
    }

    public Enrollment getEnrollment(Long id) throws RecordNotFoundException {
        return enrollmentDAO.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("履修登録が見つかりません"));
    }

    public List<Enrollment> getEnrollmentsByCourse(Long courseId) {
        return enrollmentDAO.findByCourseId(courseId);
    }

    public void addEnrollment(Enrollment enrollment)
            throws ValidationException, DuplicateRecordException {
        validate(enrollment, null);
        enrollmentDAO.insert(enrollment);
    }

    public void updateEnrollment(Enrollment enrollment)
            throws ValidationException, DuplicateRecordException, RecordNotFoundException {
        if (enrollment.getEnrollmentId() == null) {
            throw new ValidationException("更新には履修IDが必要です");
        }
        getEnrollment(enrollment.getEnrollmentId());
        validate(enrollment, enrollment.getEnrollmentId());
        enrollmentDAO.update(enrollment);
    }

    public void deleteEnrollment(Long id) throws RecordNotFoundException {
        getEnrollment(id);
        enrollmentDAO.delete(id);
    }

    public boolean isDuplicateActiveEnrollment(Long studentId, Long courseId, Long excludeId) {
        return enrollmentDAO.existsActiveEnrollment(studentId, courseId, excludeId);
    }

    private void validate(Enrollment enrollment, Long excludeId)
            throws ValidationException, DuplicateRecordException {
        if (enrollment.getStudentId() == null) {
            throw new ValidationException("学生を選択してください");
        }
        if (enrollment.getCourseId() == null) {
            throw new ValidationException("コースを選択してください");
        }
        if (enrollment.getEnrollmentDate() == null) {
            throw new ValidationException("入学日／履修日は必須です");
        }
        if (ValidationUtil.isBlank(enrollment.getAcademicYear())) {
            throw new ValidationException("年度は必須です");
        }
        if (ValidationUtil.isBlank(enrollment.getStatus())
                || !VALID_STATUS.contains(enrollment.getStatus())) {
            throw new ValidationException("履修状態が不正です");
        }

        enrollment.setAcademicYear(ValidationUtil.trim(enrollment.getAcademicYear()));

        if ("ENROLLED".equals(enrollment.getStatus())
                && enrollmentDAO.existsActiveEnrollment(
                enrollment.getStudentId(), enrollment.getCourseId(), excludeId)) {
            throw new DuplicateRecordException(
                    "この学生は既に選択したコースに履修登録されています");
        }
    }
}
