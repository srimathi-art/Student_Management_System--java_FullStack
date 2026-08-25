package com.smartattendance.service.impl;

import com.smartattendance.dto.ExamDTO;
import com.smartattendance.entity.Exam;
import com.smartattendance.exception.ResourceNotFoundException;
import com.smartattendance.repository.ExamRepository;
import com.smartattendance.service.ExamService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExamServiceImpl implements ExamService {

    private final ExamRepository examRepository;

    @Override
    @Transactional(readOnly = true)
    public List<ExamDTO> getAll() {
        return examRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    @Override
    public ExamDTO create(ExamDTO dto) {
        Exam exam = Exam.builder()
                .name(dto.getName())
                .examDate(dto.getExamDate())
                .maxMarks(dto.getMaxMarks())
                .build();
        return toDto(examRepository.save(exam));
    }

    @Override
    public ExamDTO update(Long id, ExamDTO dto) {
        Exam exam = examRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exam not found with id: " + id));

        if (dto.getName() != null) exam.setName(dto.getName());
        if (dto.getExamDate() != null) exam.setExamDate(dto.getExamDate());
        if (dto.getMaxMarks() != null) exam.setMaxMarks(dto.getMaxMarks());
        return toDto(examRepository.save(exam));
    }

    @Override
    public void delete(Long id) {
        Exam exam = examRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exam not found with id: " + id));
        examRepository.delete(exam);
    }

    private ExamDTO toDto(Exam exam) {
        return ExamDTO.builder()
                .id(exam.getId())
                .name(exam.getName())
                .examDate(exam.getExamDate())
                .maxMarks(exam.getMaxMarks())
                .build();
    }
}
