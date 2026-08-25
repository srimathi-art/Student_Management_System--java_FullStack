package com.smartattendance.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PerformanceDTO {
    private String studentId;
    private String name;
    private double attendancePercentage;
    private double averageMarksPercentage;
    private String performanceLevel;   // e.g. "Level 5 - Excellent"
    private String riskStatus;         // "Safe" | "At Risk"
}
