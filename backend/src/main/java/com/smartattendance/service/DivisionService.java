package com.smartattendance.service;

import com.smartattendance.dto.DivisionDTO;

import java.util.List;

public interface DivisionService {
    List<DivisionDTO> getAll();
    List<DivisionDTO> getByDepartment(Long departmentId);
    DivisionDTO create(DivisionDTO dto);
    DivisionDTO update(Long id, DivisionDTO dto);
    void delete(Long id);
}
