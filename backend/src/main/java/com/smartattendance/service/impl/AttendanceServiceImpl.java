package com.smartattendance.service.impl;

import com.smartattendance.dto.AttendanceRecordDTO;
import com.smartattendance.dto.AttendanceScanRequest;
import com.smartattendance.dto.AttendanceScanResponse;
import com.smartattendance.entity.Attendance;
import com.smartattendance.entity.AttendanceSession;
import com.smartattendance.entity.AttendanceStatus;
import com.smartattendance.entity.Student;
import com.smartattendance.repository.AttendanceRepository;
import com.smartattendance.repository.AttendanceSessionRepository;
import com.smartattendance.repository.StudentRepository;
import com.smartattendance.service.AttendanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AttendanceServiceImpl implements AttendanceService {

    private final StudentRepository studentRepository;
    private final AttendanceRepository attendanceRepository;
    private final AttendanceSessionRepository attendanceSessionRepository;

    /**
     * Core QR attendance flow:
     * QR -> React scanner -> POST /api/attendance/scan -> validate student ->
     * check today's attendance -> insert attendance -> return JSON result.
     */
    @Override
    @Transactional
    public AttendanceScanResponse scan(AttendanceScanRequest request) {
        LocalDate today = LocalDate.now();

        Student student = studentRepository.findByStudentId(request.getStudentId()).orElse(null);
        if (student == null) {
            return AttendanceScanResponse.builder()
                    .success(false)
                    .studentId(request.getStudentId())
                    .message("Invalid student ID")
                    .build();
        }

        if (attendanceRepository.existsByStudentIdAndAttendanceDate(student.getId(), today)) {
            return AttendanceScanResponse.builder()
                    .success(false)
                    .studentId(student.getStudentId())
                    .studentName(student.getUser().getName())
                    .message("Attendance already marked today")
                    .build();
        }

        ensureSessionExists(today);

        Attendance attendance = Attendance.builder()
                .student(student)
                .attendanceDate(today)
                .scanTime(LocalDateTime.now())
                .status(AttendanceStatus.PRESENT)
                .build();
        attendanceRepository.save(attendance);

        return AttendanceScanResponse.builder()
                .success(true)
                .studentId(student.getStudentId())
                .studentName(student.getUser().getName())
                .message("Attendance marked successfully")
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceRecordDTO> getToday() {
        LocalDate today = LocalDate.now();
        return attendanceRepository.findAll().stream()
                .filter(a -> a.getAttendanceDate().isEqual(today))
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceRecordDTO> getByStudentCode(String studentId) {
        Student student = studentRepository.findByStudentId(studentId)
                .orElseThrow(() -> new com.smartattendance.exception.StudentNotFoundException(
                        "Student not found with student ID: " + studentId));
        return attendanceRepository.findByStudentIdOrderByAttendanceDateDesc(student.getId()).stream()
                .map(this::toDto).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceRecordDTO> getHistory() {
        return attendanceRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    private void ensureSessionExists(LocalDate date) {
        attendanceSessionRepository.findBySessionDate(date).orElseGet(() ->
                attendanceSessionRepository.save(AttendanceSession.builder()
                        .sessionDate(date)
                        .isWorkingDay(true)
                        .build()));
    }

    private AttendanceRecordDTO toDto(Attendance attendance) {
        return AttendanceRecordDTO.builder()
                .id(attendance.getId())
                .studentId(attendance.getStudent().getStudentId())
                .studentName(attendance.getStudent().getUser().getName())
                .attendanceDate(attendance.getAttendanceDate())
                .scanTime(attendance.getScanTime())
                .status(attendance.getStatus().name())
                .build();
    }
}
