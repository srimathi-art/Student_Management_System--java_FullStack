package com.smartattendance.service;

import com.smartattendance.dto.MarksCreateRequest;
import com.smartattendance.dto.MarksDTO;
import com.smartattendance.dto.MarksUpdateRequest;

import java.util.List;

public interface MarksService {
    List<MarksDTO> getByStudent(Long studentId);
    List<MarksDTO> getByStudentCode(String studentId);
    MarksDTO create(MarksCreateRequest request);
    MarksDTO update(Long id, MarksUpdateRequest request);
}
