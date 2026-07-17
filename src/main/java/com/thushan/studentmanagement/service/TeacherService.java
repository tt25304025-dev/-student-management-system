package com.thushan.studentmanagement.service;

import com.thushan.studentmanagement.dao.TeacherDAO;
import com.thushan.studentmanagement.dao.impl.TeacherDAOImpl;
import com.thushan.studentmanagement.exception.DuplicateRecordException;
import com.thushan.studentmanagement.exception.RecordNotFoundException;
import com.thushan.studentmanagement.exception.ValidationException;
import com.thushan.studentmanagement.model.Teacher;
import com.thushan.studentmanagement.util.ValidationUtil;

import java.util.List;
import java.util.Set;

public class TeacherService {

    private static final Set<String> VALID_STATUS = Set.of("ACTIVE", "INACTIVE");

    private final TeacherDAO teacherDAO = new TeacherDAOImpl();

    public List<Teacher> getAllTeachers() {
        return teacherDAO.findAll();
    }

    public List<Teacher> searchTeachers(String keyword) {
        if (ValidationUtil.isBlank(keyword)) {
            return teacherDAO.findAll();
        }
        return teacherDAO.search(keyword);
    }

    public Teacher getTeacher(Long id) throws RecordNotFoundException {
        return teacherDAO.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("教員が見つかりません"));
    }

    public void addTeacher(Teacher teacher) throws ValidationException, DuplicateRecordException {
        validate(teacher, null);
        teacherDAO.insert(teacher);
    }

    public void updateTeacher(Teacher teacher)
            throws ValidationException, DuplicateRecordException, RecordNotFoundException {
        if (teacher.getTeacherId() == null) {
            throw new ValidationException("更新には教員IDが必要です");
        }
        getTeacher(teacher.getTeacherId());
        validate(teacher, teacher.getTeacherId());
        teacherDAO.update(teacher);
    }

    public void deleteTeacher(Long id) throws RecordNotFoundException {
        getTeacher(id);
        teacherDAO.delete(id);
    }

    private void validate(Teacher teacher, Long excludeId)
            throws ValidationException, DuplicateRecordException {
        if (ValidationUtil.isBlank(teacher.getEmployeeNo())) {
            throw new ValidationException("社員番号は必須です");
        }
        if (ValidationUtil.isBlank(teacher.getFirstName())) {
            throw new ValidationException("名は必須です");
        }
        if (ValidationUtil.isBlank(teacher.getLastName())) {
            throw new ValidationException("姓は必須です");
        }
        if (!ValidationUtil.isValidEmail(teacher.getEmail())) {
            throw new ValidationException("正しいメールアドレスを入力してください");
        }
        if (!ValidationUtil.isValidPhone(teacher.getPhone())) {
            throw new ValidationException("電話番号は7〜15桁で入力してください");
        }
        if (ValidationUtil.isBlank(teacher.getSpecialization())) {
            throw new ValidationException("専門分野は必須です");
        }
        if (teacher.getHireDate() == null) {
            throw new ValidationException("入社日は必須です");
        }
        if (ValidationUtil.isBlank(teacher.getStatus()) || !VALID_STATUS.contains(teacher.getStatus())) {
            throw new ValidationException("状態は ACTIVE または INACTIVE を選択してください");
        }

        teacher.setEmployeeNo(ValidationUtil.trim(teacher.getEmployeeNo()));
        teacher.setFirstName(ValidationUtil.trim(teacher.getFirstName()));
        teacher.setLastName(ValidationUtil.trim(teacher.getLastName()));
        teacher.setEmail(ValidationUtil.trim(teacher.getEmail()).toLowerCase());
        teacher.setPhone(ValidationUtil.trim(teacher.getPhone()));
        teacher.setSpecialization(ValidationUtil.trim(teacher.getSpecialization()));

        if (teacherDAO.existsByEmployeeNo(teacher.getEmployeeNo(), excludeId)) {
            throw new DuplicateRecordException("この社員番号は既に登録されています");
        }
        if (teacherDAO.existsByEmail(teacher.getEmail(), excludeId)) {
            throw new DuplicateRecordException("このメールアドレスは既に登録されています");
        }
    }
}
