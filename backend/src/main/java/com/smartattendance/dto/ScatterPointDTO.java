package com.smartattendance.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScatterPointDTO {
    private String studentId;
    private String name;
    private double attendancePercentage;
    private double marksPercentage;
}
