package com.thushan.studentmanagement.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DashboardSummary implements Serializable {

    private static final long serialVersionUID = 1L;

    private int totalStudents;
    private int totalTeachers;
    private int totalCourses;
    private int totalEnrollments;
    private int todayAttendanceCount;

    private List<Student> recentStudents = new ArrayList<>();
    private List<Map<String, Object>> courseEnrollmentSummary = new ArrayList<>();

    public int getTotalStudents() {
        return totalStudents;
    }

    public void setTotalStudents(int totalStudents) {
        this.totalStudents = totalStudents;
    }

    public int getTotalTeachers() {
        return totalTeachers;
    }

    public void setTotalTeachers(int totalTeachers) {
        this.totalTeachers = totalTeachers;
    }

    public int getTotalCourses() {
        return totalCourses;
    }

    public void setTotalCourses(int totalCourses) {
        this.totalCourses = totalCourses;
    }

    public int getTotalEnrollments() {
        return totalEnrollments;
    }

    public void setTotalEnrollments(int totalEnrollments) {
        this.totalEnrollments = totalEnrollments;
    }

    public int getTodayAttendanceCount() {
        return todayAttendanceCount;
    }

    public void setTodayAttendanceCount(int todayAttendanceCount) {
        this.todayAttendanceCount = todayAttendanceCount;
    }

    public List<Student> getRecentStudents() {
        return recentStudents;
    }

    public void setRecentStudents(List<Student> recentStudents) {
        this.recentStudents = recentStudents;
    }

    public List<Map<String, Object>> getCourseEnrollmentSummary() {
        return courseEnrollmentSummary;
    }

    public void setCourseEnrollmentSummary(List<Map<String, Object>> courseEnrollmentSummary) {
        this.courseEnrollmentSummary = courseEnrollmentSummary;
    }
}
