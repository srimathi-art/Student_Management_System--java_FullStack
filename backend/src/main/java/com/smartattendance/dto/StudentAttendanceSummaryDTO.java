package com.smartattendance.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentAttendanceSummaryDTO {
    private String studentId;
    private String name;
    private long presentDays;
    private long totalWorkingDays;
    private double attendancePercentage;
    private String status; // Excellent, Good, Warning, Critical
}
