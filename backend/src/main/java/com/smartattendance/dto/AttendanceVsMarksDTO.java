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
public class AttendanceVsMarksDTO {
    private List<ScatterPointDTO> points;
    private double correlationCoefficient;
    private String interpretation;
}
