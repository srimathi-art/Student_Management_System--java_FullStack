package com.smartattendance.service.impl;

import com.smartattendance.dto.SubjectDTO;
import com.smartattendance.entity.Department;
import com.smartattendance.entity.Subject;
import com.smartattendance.exception.DuplicateResourceException;
import com.smartattendance.exception.ResourceNotFoundException;
import com.smartattendance.repository.DepartmentRepository;
import com.smartattendance.repository.SubjectRepository;
import com.smartattendance.service.SubjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SubjectServiceImpl implements SubjectService {

    private final SubjectRepository subjectRepository;
    private final DepartmentRepository departmentRepository;

    @Override
    @Transactional(readOnly = true)
    public List<SubjectDTO> getAll() {
        return subjectRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    @Override
    public SubjectDTO create(SubjectDTO dto) {
        if (subjectRepository.existsByCode(dto.getCode())) {
            throw new DuplicateResourceException("Subject code already exists: " + dto.getCode());
        }
        Department department = departmentRepository.findById(dto.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + dto.getDepartmentId()));

        Subject subject = Subject.builder()
                .code(dto.getCode())
                .name(dto.getName())
                .department(department)
                .semester(dto.getSemester())
                .build();
        return toDto(subjectRepository.save(subject));
    }

    @Override
    public SubjectDTO update(Long id, SubjectDTO dto) {
        Subject subject = subjectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found with id: " + id));

        if (dto.getName() != null) subject.setName(dto.getName());
        if (dto.getSemester() != null) subject.setSemester(dto.getSemester());
        if (dto.getDepartmentId() != null) {
            Department department = departmentRepository.findById(dto.getDepartmentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + dto.getDepartmentId()));
            subject.setDepartment(department);
        }
        return toDto(subjectRepository.save(subject));
    }

    @Override
    public void delete(Long id) {
        Subject subject = subjectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found with id: " + id));
        subjectRepository.delete(subject);
    }

    private SubjectDTO toDto(Subject subject) {
        return SubjectDTO.builder()
                .id(subject.getId())
                .code(subject.getCode())
                .name(subject.getName())
                .departmentId(subject.getDepartment().getId())
                .departmentName(subject.getDepartment().getName())
                .semester(subject.getSemester())
                .build();
    }
}
