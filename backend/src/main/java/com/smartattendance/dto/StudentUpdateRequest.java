package com.smartattendance.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class StudentUpdateRequest {
    private Long departmentId;
    private Long divisionId;
    private Integer academicYear;

    @Min(1)
    @Max(8)
    private Integer semester;

    private String phone;
    private String address;
}
