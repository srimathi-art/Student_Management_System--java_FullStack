package com.smartattendance.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Generic label/value pair used to feed Recharts components on the frontend
 * (e.g. daily attendance trend, department-wise attendance, subject-wise marks).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NameValueDTO {
    private String label;
    private double value;
}
