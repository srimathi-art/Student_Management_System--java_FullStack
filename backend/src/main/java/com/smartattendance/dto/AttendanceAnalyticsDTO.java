package com.smartattendance.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceAnalyticsDTO {
    private double overallAttendancePercentage;
    private List<NameValueDTO> dailyTrend;
    private List<NameValueDTO> weeklyTrend;
    private List<NameValueDTO> monthlyTrend;
    private List<NameValueDTO> departmentWise;
    private List<NameValueDTO> divisionWise;
    private List<NameValueDTO> semesterWise;
    private List<StudentAttendanceSummaryDTO> lowAttendanceStudents;
    private String lowestAttendanceDepartment;
    private String lowestAttendanceDivision;
}
