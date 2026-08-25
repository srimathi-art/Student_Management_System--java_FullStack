package com.smartattendance.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentDTO {
    private Long id;
    private Long userId;
    private String name;
    private String email;
    private String studentId;
    private String rollNumber;
    private Long departmentId;
    private String departmentName;
    private Long divisionId;
    private String divisionName;
    private Integer academicYear;
    private Integer semester;
    private String phone;
    private String address;
}
