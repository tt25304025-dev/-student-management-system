package com.thushan.studentmanagement.service;

import com.thushan.studentmanagement.dao.StudentDAO;
import com.thushan.studentmanagement.dao.impl.StudentDAOImpl;
import com.thushan.studentmanagement.exception.DuplicateRecordException;
import com.thushan.studentmanagement.exception.RecordNotFoundException;
import com.thushan.studentmanagement.exception.ValidationException;
import com.thushan.studentmanagement.model.Student;
import com.thushan.studentmanagement.util.ValidationUtil;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

public class StudentService {

    private static final Set<String> VALID_STATUS =
            Set.of("ACTIVE", "INACTIVE", "GRADUATED", "SUSPENDED");
    private static final Set<String> VALID_GENDER = Set.of("MALE", "FEMALE", "OTHER");

    private final StudentDAO studentDAO = new StudentDAOImpl();

    public List<Student> getAllStudents() {
        return studentDAO.findAll();
    }

    public List<Student> searchStudents(String name, String registrationNo, String status) {
        return studentDAO.search(name, registrationNo, status);
    }

    public Student getStudent(Long id) throws RecordNotFoundException {
        return studentDAO.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("学生が見つかりません"));
    }

    public void addStudent(Student student) throws ValidationException, DuplicateRecordException {
        validate(student, null);
        studentDAO.insert(student);
    }

    public void updateStudent(Student student) throws ValidationException, DuplicateRecordException, RecordNotFoundException {
        if (student.getStudentId() == null) {
            throw new ValidationException("更新には学生IDが必要です");
        }
        getStudent(student.getStudentId());
        validate(student, student.getStudentId());
        studentDAO.update(student);
    }

    public void deleteStudent(Long id) throws RecordNotFoundException {
        getStudent(id);
        studentDAO.delete(id);
    }

    public void validate(Student student, Long excludeId) throws ValidationException, DuplicateRecordException {
        if (ValidationUtil.isBlank(student.getRegistrationNo())) {
            throw new ValidationException("学籍番号は必須です");
        }
        if (ValidationUtil.isBlank(student.getFirstName())) {
            throw new ValidationException("名は必須です");
        }
        if (ValidationUtil.isBlank(student.getLastName())) {
            throw new ValidationException("姓は必須です");
        }
        if (student.getDateOfBirth() == null) {
            throw new ValidationException("生年月日は必須です");
        }
        if (ValidationUtil.isBlank(student.getGender()) || !VALID_GENDER.contains(student.getGender())) {
            throw new ValidationException("性別は MALE / FEMALE / OTHER のいずれかを選択してください");
        }
        if (!ValidationUtil.isValidEmail(student.getEmail())) {
            throw new ValidationException("正しいメールアドレスを入力してください");
        }
        if (!ValidationUtil.isValidPhone(student.getPhone())) {
            throw new ValidationException("電話番号は7〜15桁で入力してください");
        }
        if (ValidationUtil.isBlank(student.getAddress())) {
            throw new ValidationException("住所は必須です");
        }
        if (student.getEnrollmentDate() == null) {
            throw new ValidationException("入学日／履修日は必須です");
        }
        if (ValidationUtil.isBlank(student.getStatus()) || !VALID_STATUS.contains(student.getStatus())) {
            throw new ValidationException("学生の状態が不正です");
        }

        student.setRegistrationNo(ValidationUtil.trim(student.getRegistrationNo()));
        student.setFirstName(ValidationUtil.trim(student.getFirstName()));
        student.setLastName(ValidationUtil.trim(student.getLastName()));
        student.setEmail(ValidationUtil.trim(student.getEmail()).toLowerCase());
        student.setPhone(ValidationUtil.trim(student.getPhone()));
        student.setAddress(ValidationUtil.trim(student.getAddress()));

        if (studentDAO.existsByRegistrationNo(student.getRegistrationNo(), excludeId)) {
            throw new DuplicateRecordException("この学籍番号は既に登録されています");
        }
        if (studentDAO.existsByEmail(student.getEmail(), excludeId)) {
            throw new DuplicateRecordException("このメールアドレスは既に登録されています");
        }
    }

    public List<String> getStatusOptions() {
        return Arrays.asList("ACTIVE", "INACTIVE", "GRADUATED", "SUSPENDED");
    }
}
