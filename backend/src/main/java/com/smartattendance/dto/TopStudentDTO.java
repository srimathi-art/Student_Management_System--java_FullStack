package com.smartattendance.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TopStudentDTO {
    private String studentId;
    private String name;
    private double averageMarksPercentage;
    private double attendancePercentage;
}
