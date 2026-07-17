package com.thushan.studentmanagement.service;

import com.thushan.studentmanagement.dao.ResultDAO;
import com.thushan.studentmanagement.dao.impl.ResultDAOImpl;
import com.thushan.studentmanagement.exception.RecordNotFoundException;
import com.thushan.studentmanagement.exception.ValidationException;
import com.thushan.studentmanagement.model.ExaminationResult;
import com.thushan.studentmanagement.util.ValidationUtil;

import java.util.List;

public class ResultService {

    private final ResultDAO resultDAO = new ResultDAOImpl();

    public List<ExaminationResult> getAllResults() {
        return resultDAO.findAll();
    }

    public List<ExaminationResult> filterResults(Long studentId, Long courseId) {
        return resultDAO.filter(studentId, courseId);
    }

    public ExaminationResult getResult(Long id) throws RecordNotFoundException {
        return resultDAO.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("成績が見つかりません"));
    }

    public void addResult(ExaminationResult result) throws ValidationException {
        validate(result);
        result.setGrade(ValidationUtil.calculateGrade(result.getMarks()));
        resultDAO.insert(result);
    }

    public void updateResult(ExaminationResult result)
            throws ValidationException, RecordNotFoundException {
        if (result.getResultId() == null) {
            throw new ValidationException("更新には成績IDが必要です");
        }
        getResult(result.getResultId());
        validate(result);
        result.setGrade(ValidationUtil.calculateGrade(result.getMarks()));
        resultDAO.update(result);
    }

    public void deleteResult(Long id) throws RecordNotFoundException {
        getResult(id);
        resultDAO.delete(id);
    }

    private void validate(ExaminationResult result) throws ValidationException {
        if (result.getStudentId() == null) {
            throw new ValidationException("学生を選択してください");
        }
        if (result.getCourseId() == null) {
            throw new ValidationException("コースを選択してください");
        }
        if (ValidationUtil.isBlank(result.getSubjectName())) {
            throw new ValidationException("科目名は必須です");
        }
        if (ValidationUtil.isBlank(result.getExamName())) {
            throw new ValidationException("試験名は必須です");
        }
        if (!ValidationUtil.isValidMarks(result.getMarks())) {
            throw new ValidationException("点数は0〜100の範囲で入力してください");
        }
        if (result.getExamDate() == null) {
            throw new ValidationException("試験日は必須です");
        }

        result.setSubjectName(ValidationUtil.trim(result.getSubjectName()));
        result.setExamName(ValidationUtil.trim(result.getExamName()));
        if (result.getRemark() != null) {
            result.setRemark(ValidationUtil.trim(result.getRemark()));
        }
    }
}
