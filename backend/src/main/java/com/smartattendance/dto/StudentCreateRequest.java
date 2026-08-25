package com.smartattendance.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class StudentCreateRequest {

    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;

    @NotBlank(message = "Student ID is required")
    private String studentId;

    @NotBlank(message = "Roll number is required")
    private String rollNumber;

    @NotNull(message = "Department id is required")
    private Long departmentId;

    @NotNull(message = "Division id is required")
    private Long divisionId;

    @NotNull(message = "Academic year is required")
    private Integer academicYear;

    @NotNull(message = "Semester is required")
    @Min(1)
    @Max(8)
    private Integer semester;

    private String phone;
    private String address;
}
