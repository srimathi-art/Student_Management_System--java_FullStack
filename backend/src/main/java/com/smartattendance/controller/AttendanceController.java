package com.smartattendance.controller;

import com.smartattendance.dto.ApiResponse;
import com.smartattendance.dto.AttendanceRecordDTO;
import com.smartattendance.dto.AttendanceScanRequest;
import com.smartattendance.dto.AttendanceScanResponse;
import com.smartattendance.service.AttendanceService;
import com.smartattendance.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService attendanceService;
    private final StudentService studentService;

    /**
     * QR
     *  -> React QR Scanner
     *  -> POST /api/attendance/scan
     *  -> Spring Boot
     *  -> AttendanceService
     *  -> Validate student -> Check today's attendance -> Insert attendance
     *  -> Return JSON result
     *  -> React notification
     */
    @PostMapping("/scan")
    public ResponseEntity<AttendanceScanResponse> scan(@Valid @RequestBody AttendanceScanRequest request) {
        return ResponseEntity.ok(attendanceService.scan(request));
    }

    @GetMapping("/today")
    public ResponseEntity<ApiResponse<List<AttendanceRecordDTO>>> today() {
        return ResponseEntity.ok(ApiResponse.ok(attendanceService.getToday()));
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<ApiResponse<List<AttendanceRecordDTO>>> byStudent(@PathVariable String studentId) {
        return ResponseEntity.ok(ApiResponse.ok(attendanceService.getByStudentCode(studentId)));
    }

    /**
     * Self-service endpoint: logged-in student views their own attendance history.
     */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<List<AttendanceRecordDTO>>> myAttendance(Authentication authentication) {
        String email = authentication.getName();
        String studentCode = studentService.getByUserEmail(email).getStudentId();
        return ResponseEntity.ok(ApiResponse.ok(attendanceService.getByStudentCode(studentCode)));
    }

    @GetMapping("/history")
    public ResponseEntity<ApiResponse<List<AttendanceRecordDTO>>> history() {
        return ResponseEntity.ok(ApiResponse.ok(attendanceService.getHistory()));
    }
}
