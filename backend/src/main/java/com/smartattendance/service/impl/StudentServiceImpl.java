package com.smartattendance.service.impl;

import com.smartattendance.dto.StudentCreateRequest;
import com.smartattendance.dto.StudentDTO;
import com.smartattendance.dto.StudentUpdateRequest;
import com.smartattendance.entity.*;
import com.smartattendance.exception.DuplicateResourceException;
import com.smartattendance.exception.DuplicateStudentException;
import com.smartattendance.exception.ResourceNotFoundException;
import com.smartattendance.exception.StudentNotFoundException;
import com.smartattendance.exception.UserNotFoundException;
import com.smartattendance.repository.*;
import com.smartattendance.service.StudentService;
import com.smartattendance.specification.StudentSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final DivisionRepository divisionRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public List<StudentDTO> getAll(Long departmentId, Long divisionId, Integer academicYear, Integer semester) {
        return studentRepository.findAll(
                        StudentSpecification.withFilters(departmentId, divisionId, academicYear, semester))
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public StudentDTO getById(Long id) {
        return toDto(findOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public StudentDTO getByStudentCode(String studentId) {
        return toDto(studentRepository.findByStudentId(studentId)
                .orElseThrow(() -> new StudentNotFoundException("Student not found with student ID: " + studentId)));
    }

    @Override
    @Transactional(readOnly = true)
    public StudentDTO getByUserEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));
        return toDto(studentRepository.findByUserId(user.getId())
                .orElseThrow(() -> new StudentNotFoundException("Student profile not found for this account")));
    }

    @Override
    public StudentDTO create(StudentCreateRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email is already registered: " + request.getEmail());
        }
        if (studentRepository.existsByStudentId(request.getStudentId())) {
            throw new DuplicateStudentException("Student ID already exists: " + request.getStudentId());
        }
        if (studentRepository.existsByRollNumber(request.getRollNumber())) {
            throw new DuplicateStudentException("Roll number already exists: " + request.getRollNumber());
        }

        Department department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + request.getDepartmentId()));
        Division division = divisionRepository.findById(request.getDivisionId())
                .orElseThrow(() -> new ResourceNotFoundException("Division not found with id: " + request.getDivisionId()));

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.STUDENT)
                .build();
        userRepository.save(user);

        Student student = Student.builder()
                .user(user)
                .studentId(request.getStudentId())
                .rollNumber(request.getRollNumber())
                .department(department)
                .division(division)
                .academicYear(request.getAcademicYear())
                .semester(request.getSemester())
                .phone(request.getPhone())
                .address(request.getAddress())
                .build();

        return toDto(studentRepository.save(student));
    }

    @Override
    public StudentDTO update(Long id, StudentUpdateRequest request) {
        Student student = findOrThrow(id);

        if (request.getDepartmentId() != null) {
            Department department = departmentRepository.findById(request.getDepartmentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + request.getDepartmentId()));
            student.setDepartment(department);
        }
        if (request.getDivisionId() != null) {
            Division division = divisionRepository.findById(request.getDivisionId())
                    .orElseThrow(() -> new ResourceNotFoundException("Division not found with id: " + request.getDivisionId()));
            student.setDivision(division);
        }
        if (request.getAcademicYear() != null) student.setAcademicYear(request.getAcademicYear());
        if (request.getSemester() != null) student.setSemester(request.getSemester());
        if (request.getPhone() != null) student.setPhone(request.getPhone());
        if (request.getAddress() != null) student.setAddress(request.getAddress());

        return toDto(studentRepository.save(student));
    }

    @Override
    public void delete(Long id) {
        Student student = findOrThrow(id);
        Long userId = student.getUser().getId();
        studentRepository.delete(student);
        userRepository.deleteById(userId);
    }

    private Student findOrThrow(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException("Student not found with id: " + id));
    }

    private StudentDTO toDto(Student student) {
        return StudentDTO.builder()
                .id(student.getId())
                .userId(student.getUser().getId())
                .name(student.getUser().getName())
                .email(student.getUser().getEmail())
                .studentId(student.getStudentId())
                .rollNumber(student.getRollNumber())
                .departmentId(student.getDepartment().getId())
                .departmentName(student.getDepartment().getName())
                .divisionId(student.getDivision().getId())
                .divisionName(student.getDivision().getName())
                .academicYear(student.getAcademicYear())
                .semester(student.getSemester())
                .phone(student.getPhone())
                .address(student.getAddress())
                .build();
    }
}
