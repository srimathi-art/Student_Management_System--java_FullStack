package com.smartattendance.service.impl;

import com.smartattendance.dto.DivisionDTO;
import com.smartattendance.entity.Department;
import com.smartattendance.entity.Division;
import com.smartattendance.exception.DuplicateResourceException;
import com.smartattendance.exception.ResourceNotFoundException;
import com.smartattendance.repository.DepartmentRepository;
import com.smartattendance.repository.DivisionRepository;
import com.smartattendance.service.DivisionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DivisionServiceImpl implements DivisionService {

    private final DivisionRepository divisionRepository;
    private final DepartmentRepository departmentRepository;

    @Override
    @Transactional(readOnly = true)
    public List<DivisionDTO> getAll() {
        return divisionRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<DivisionDTO> getByDepartment(Long departmentId) {
        return divisionRepository.findByDepartmentId(departmentId).stream()
                .map(this::toDto).collect(Collectors.toList());
    }

    @Override
    public DivisionDTO create(DivisionDTO dto) {
        Department department = departmentRepository.findById(dto.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + dto.getDepartmentId()));

        if (divisionRepository.existsByNameIgnoreCaseAndDepartmentId(dto.getName(), department.getId())) {
            throw new DuplicateResourceException("Division " + dto.getName() + " already exists in this department");
        }

        Division division = Division.builder().name(dto.getName()).department(department).build();
        return toDto(divisionRepository.save(division));
    }

    @Override
    public DivisionDTO update(Long id, DivisionDTO dto) {
        Division division = divisionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Division not found with id: " + id));

        if (dto.getDepartmentId() != null) {
            Department department = departmentRepository.findById(dto.getDepartmentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + dto.getDepartmentId()));
            division.setDepartment(department);
        }
        if (dto.getName() != null) {
            division.setName(dto.getName());
        }
        return toDto(divisionRepository.save(division));
    }

    @Override
    public void delete(Long id) {
        Division division = divisionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Division not found with id: " + id));
        divisionRepository.delete(division);
    }

    private DivisionDTO toDto(Division division) {
        return DivisionDTO.builder()
                .id(division.getId())
                .name(division.getName())
                .departmentId(division.getDepartment().getId())
                .departmentName(division.getDepartment().getName())
                .build();
    }
}
