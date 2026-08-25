package com.smartattendance.service.impl;

import com.smartattendance.dto.MarksCreateRequest;
import com.smartattendance.dto.MarksDTO;
import com.smartattendance.dto.MarksUpdateRequest;
import com.smartattendance.entity.Exam;
import com.smartattendance.entity.Marks;
import com.smartattendance.entity.Student;
import com.smartattendance.entity.Subject;
import com.smartattendance.exception.DuplicateResourceException;
import com.smartattendance.exception.ResourceNotFoundException;
import com.smartattendance.exception.StudentNotFoundException;
import com.smartattendance.repository.ExamRepository;
import com.smartattendance.repository.MarksRepository;
import com.smartattendance.repository.StudentRepository;
import com.smartattendance.repository.SubjectRepository;
import com.smartattendance.service.MarksService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MarksServiceImpl implements MarksService {

    private final MarksRepository marksRepository;
    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;
    private final ExamRepository examRepository;

    @Override
    @Transactional(readOnly = true)
    public List<MarksDTO> getByStudent(Long studentId) {
        return marksRepository.findByStudentId(studentId).stream().map(this::toDto).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<MarksDTO> getByStudentCode(String studentId) {
        Student student = studentRepository.findByStudentId(studentId)
                .orElseThrow(() -> new StudentNotFoundException("Student not found with student ID: " + studentId));
        return getByStudent(student.getId());
    }

    @Override
    public MarksDTO create(MarksCreateRequest request) {
        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new StudentNotFoundException("Student not found with id: " + request.getStudentId()));
        Subject subject = subjectRepository.findById(request.getSubjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found with id: " + request.getSubjectId()));
        Exam exam = examRepository.findById(request.getExamId())
                .orElseThrow(() -> new ResourceNotFoundException("Exam not found with id: " + request.getExamId()));

        if (marksRepository.existsByStudentIdAndSubjectIdAndExamId(student.getId(), subject.getId(), exam.getId())) {
            throw new DuplicateResourceException("Marks already recorded for this student, subject and exam");
        }

        if (request.getMarksObtained() > exam.getMaxMarks()) {
            throw new IllegalArgumentException("Marks obtained cannot exceed max marks of " + exam.getMaxMarks());
        }

        Marks marks = Marks.builder()
                .student(student)
                .subject(subject)
                .exam(exam)
                .marksObtained(request.getMarksObtained())
                .build();

        return toDto(marksRepository.save(marks));
    }

    @Override
    public MarksDTO update(Long id, MarksUpdateRequest request) {
        Marks marks = marksRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Marks record not found with id: " + id));

        if (request.getMarksObtained() > marks.getExam().getMaxMarks()) {
            throw new IllegalArgumentException("Marks obtained cannot exceed max marks of " + marks.getExam().getMaxMarks());
        }

        marks.setMarksObtained(request.getMarksObtained());
        return toDto(marksRepository.save(marks));
    }

    private MarksDTO toDto(Marks marks) {
        double percentage = (marks.getMarksObtained() / marks.getExam().getMaxMarks()) * 100.0;
        return MarksDTO.builder()
                .id(marks.getId())
                .studentId(marks.getStudent().getId())
                .studentName(marks.getStudent().getUser().getName())
                .subjectId(marks.getSubject().getId())
                .subjectName(marks.getSubject().getName())
                .examId(marks.getExam().getId())
                .examName(marks.getExam().getName())
                .marksObtained(marks.getMarksObtained())
                .maxMarks(marks.getExam().getMaxMarks())
                .percentage(Math.round(percentage * 100.0) / 100.0)
                .build();
    }
}
