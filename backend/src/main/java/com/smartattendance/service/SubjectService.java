package com.smartattendance.service;

import com.smartattendance.dto.SubjectDTO;

import java.util.List;

public interface SubjectService {
    List<SubjectDTO> getAll();
    SubjectDTO create(SubjectDTO dto);
    SubjectDTO update(Long id, SubjectDTO dto);
    void delete(Long id);
}
