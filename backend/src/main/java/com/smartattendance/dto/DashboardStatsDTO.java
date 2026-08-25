package com.smartattendance.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatsDTO {
    private long totalStudents;
    private long presentToday;
    private long absentToday;
    private double attendancePercentageToday;
    private double averageMarksPercentage;
    private long studentsBelowThreshold;
    private long studentsAtRisk;
    private java.util.List<TopStudentDTO> topPerformers;
}
