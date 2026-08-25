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
public class StudentAnalyticsDTO {
    private String studentId;
    private String name;
    private long totalWorkingDays;
    private long presentDays;
    private long absentDays;
    private double attendancePercentage;
    private double averageMarks;
    private List<NameValueDTO> subjectWiseMarks;
    private List<AttendanceRecordDTO> attendanceHistory;
    private String performanceLevel;
    private String riskStatus;
}
