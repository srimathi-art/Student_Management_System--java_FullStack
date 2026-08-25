package com.smartattendance.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AttendanceScanRequest {

    @NotBlank(message = "Student ID is required")
    private String studentId;
}
