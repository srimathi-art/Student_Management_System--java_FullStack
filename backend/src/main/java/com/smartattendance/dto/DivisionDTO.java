package com.smartattendance.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DivisionDTO {
    private Long id;

    @NotBlank(message = "Division name is required")
    private String name;

    @NotNull(message = "Department id is required")
    private Long departmentId;

    private String departmentName;
}
