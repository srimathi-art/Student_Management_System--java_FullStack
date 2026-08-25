package com.smartattendance.service;

import com.smartattendance.dto.ExamDTO;

import java.util.List;

public interface ExamService {
    List<ExamDTO> getAll();
    ExamDTO create(ExamDTO dto);
    ExamDTO update(Long id, ExamDTO dto);
    void delete(Long id);
}
