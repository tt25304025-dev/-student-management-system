package com.thushan.studentmanagement.service;

import com.thushan.studentmanagement.dao.AttendanceDAO;
import com.thushan.studentmanagement.dao.impl.AttendanceDAOImpl;
import com.thushan.studentmanagement.exception.DuplicateRecordException;
import com.thushan.studentmanagement.exception.RecordNotFoundException;
import com.thushan.studentmanagement.exception.ValidationException;
import com.thushan.studentmanagement.model.Attendance;
import com.thushan.studentmanagement.util.ValidationUtil;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

public class AttendanceService {

    private static final Set<String> VALID_STATUS =
            Set.of("PRESENT", "ABSENT", "LATE", "EXCUSED");

    private final AttendanceDAO attendanceDAO = new AttendanceDAOImpl();

    public List<Attendance> getHistory(Long studentId, Long courseId, LocalDate date) {
        return attendanceDAO.findHistory(studentId, courseId, date);
    }

    public Attendance getAttendance(Long id) throws RecordNotFoundException {
        return attendanceDAO.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("出席記録が見つかりません"));
    }

    public void saveAttendance(Attendance attendance)
            throws ValidationException, DuplicateRecordException {
        validate(attendance, null);
        attendanceDAO.insert(attendance);
    }

    public void updateAttendance(Attendance attendance)
            throws ValidationException, DuplicateRecordException, RecordNotFoundException {
        if (attendance.getAttendanceId() == null) {
            throw new ValidationException("更新には出席IDが必要です");
        }
        getAttendance(attendance.getAttendanceId());
        validate(attendance, attendance.getAttendanceId());
        attendanceDAO.update(attendance);
    }

    public boolean isDuplicateAttendance(Long studentId, Long courseId, LocalDate date, Long excludeId) {
        return attendanceDAO.exists(studentId, courseId, date, excludeId);
    }

    private void validate(Attendance attendance, Long excludeId)
            throws ValidationException, DuplicateRecordException {
        if (attendance.getStudentId() == null) {
            throw new ValidationException("学生を選択してください");
        }
        if (attendance.getCourseId() == null) {
            throw new ValidationException("コースを選択してください");
        }
        if (attendance.getAttendanceDate() == null) {
            throw new ValidationException("出席日は必須です");
        }
        if (ValidationUtil.isBlank(attendance.getStatus())
                || !VALID_STATUS.contains(attendance.getStatus())) {
            throw new ValidationException("出席状態が不正です");
        }
        if (attendance.getRemark() != null) {
            attendance.setRemark(ValidationUtil.trim(attendance.getRemark()));
        }

        if (attendanceDAO.exists(attendance.getStudentId(), attendance.getCourseId(),
                attendance.getAttendanceDate(), excludeId)) {
            throw new DuplicateRecordException(
                    "この学生・コース・日付の出席は既に登録されています");
        }
    }
}
