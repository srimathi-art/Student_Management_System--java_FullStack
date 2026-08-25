package com.smartattendance.service;

import com.smartattendance.dto.*;

public interface AnalyticsService {
    DashboardStatsDTO getDashboardStats();

    AttendanceAnalyticsDTO getAttendanceAnalytics(Long departmentId, Long divisionId,
                                                   Integer academicYear, Integer semester);

    MarksAnalyticsDTO getMarksAnalytics(Long departmentId, Long subjectId, Long examId);

    java.util.List<PerformanceDTO> getPerformanceAnalytics(Long departmentId, Long divisionId);

    AttendanceVsMarksDTO getAttendanceVsMarks(Long departmentId);

    StudentAnalyticsDTO getStudentAnalytics(String studentCode);
}
