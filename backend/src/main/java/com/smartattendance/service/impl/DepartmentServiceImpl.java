package com.smartattendance.service.impl;

import com.smartattendance.dto.DepartmentDTO;
import com.smartattendance.entity.Department;
import com.smartattendance.exception.DuplicateResourceException;
import com.smartattendance.exception.ResourceNotFoundException;
import com.smartattendance.repository.DepartmentRepository;
import com.smartattendance.repository.StudentRepository;
import com.smartattendance.service.DepartmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final StudentRepository studentRepository;

    @Override
    @Transactional(readOnly = true)
    public List<DepartmentDTO> getAll() {
        return departmentRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public DepartmentDTO getById(Long id) {
        return toDto(findOrThrow(id));
    }

    @Override
    public DepartmentDTO create(DepartmentDTO dto) {
        if (departmentRepository.existsByNameIgnoreCase(dto.getName())) {
            throw new DuplicateResourceException("Department already exists: " + dto.getName());
        }
        Department department = Department.builder().name(dto.getName()).build();
        return toDto(departmentRepository.save(department));
    }

    @Override
    public DepartmentDTO update(Long id, DepartmentDTO dto) {
        Department department = findOrThrow(id);
        department.setName(dto.getName());
        return toDto(departmentRepository.save(department));
    }

    @Override
    public void delete(Long id) {
        Department department = findOrThrow(id);
        departmentRepository.delete(department);
    }

    private Department findOrThrow(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + id));
    }

    private DepartmentDTO toDto(Department department) {
        return DepartmentDTO.builder()
                .id(department.getId())
                .name(department.getName())
                .divisionCount(department.getDivisions() != null ? department.getDivisions().size() : 0)
                .studentCount(studentRepository.countByDepartmentId(department.getId()))
                .build();
    }
}
