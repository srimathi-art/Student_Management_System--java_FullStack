package com.smartattendance.service;

import com.smartattendance.dto.AttendanceScanRequest;
import com.smartattendance.dto.AttendanceScanResponse;
import com.smartattendance.entity.*;
import com.smartattendance.repository.AttendanceRepository;
import com.smartattendance.repository.AttendanceSessionRepository;
import com.smartattendance.repository.StudentRepository;
import com.smartattendance.service.impl.AttendanceServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AttendanceServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private AttendanceRepository attendanceRepository;

    @Mock
    private AttendanceSessionRepository attendanceSessionRepository;

    @InjectMocks
    private AttendanceServiceImpl attendanceService;

    private Student sampleStudent;

    @BeforeEach
    void setUp() {
        User user = User.builder().id(1L).name("Srimathi").email("student1@example.com").role(Role.STUDENT).build();
        Department dept = Department.builder().id(1L).name("Information Technology").build();
        Division division = Division.builder().id(1L).name("A").department(dept).build();
        sampleStudent = Student.builder()
                .id(1L)
                .user(user)
                .studentId("IT2025001")
                .rollNumber("R1001")
                .department(dept)
                .division(division)
                .academicYear(2026)
                .semester(5)
                .build();
    }

    @Test
    void scan_marksAttendanceSuccessfully_whenStudentValidAndNotAlreadyMarked() {
        AttendanceScanRequest request = new AttendanceScanRequest();
        request.setStudentId("IT2025001");

        when(studentRepository.findByStudentId("IT2025001")).thenReturn(Optional.of(sampleStudent));
        when(attendanceRepository.existsByStudentIdAndAttendanceDate(anyLong(), any())).thenReturn(false);
        when(attendanceSessionRepository.findBySessionDate(any())).thenReturn(Optional.empty());

        AttendanceScanResponse response = attendanceService.scan(request);

        assertTrue(response.isSuccess());
        assertEquals("IT2025001", response.getStudentId());
        assertEquals("Attendance marked successfully", response.getMessage());
        verify(attendanceRepository, times(1)).save(any(Attendance.class));
    }

    @Test
    void scan_returnsFailure_whenAttendanceAlreadyMarkedToday() {
        AttendanceScanRequest request = new AttendanceScanRequest();
        request.setStudentId("IT2025001");

        when(studentRepository.findByStudentId("IT2025001")).thenReturn(Optional.of(sampleStudent));
        when(attendanceRepository.existsByStudentIdAndAttendanceDate(anyLong(), any())).thenReturn(true);

        AttendanceScanResponse response = attendanceService.scan(request);

        assertFalse(response.isSuccess());
        assertEquals("Attendance already marked today", response.getMessage());
        verify(attendanceRepository, never()).save(any(Attendance.class));
    }

    @Test
    void scan_returnsFailure_whenStudentIdInvalid() {
        AttendanceScanRequest request = new AttendanceScanRequest();
        request.setStudentId("INVALID_ID");

        when(studentRepository.findByStudentId("INVALID_ID")).thenReturn(Optional.empty());

        AttendanceScanResponse response = attendanceService.scan(request);

        assertFalse(response.isSuccess());
        assertEquals("Invalid student ID", response.getMessage());
        verify(attendanceRepository, never()).save(any(Attendance.class));
    }
}
