package com.smartattendance.service;

import com.smartattendance.dto.StudentCreateRequest;
import com.smartattendance.dto.StudentDTO;
import com.smartattendance.dto.StudentUpdateRequest;

import java.util.List;

public interface StudentService {
    List<StudentDTO> getAll(Long departmentId, Long divisionId, Integer academicYear, Integer semester);
    StudentDTO getById(Long id);
    StudentDTO getByStudentCode(String studentId);
    StudentDTO getByUserEmail(String email);
    StudentDTO create(StudentCreateRequest request);
    StudentDTO update(Long id, StudentUpdateRequest request);
    void delete(Long id);
}
