package com.smartattendance.controller;

import com.smartattendance.dto.*;
import com.smartattendance.service.AnalyticsService;
import com.smartattendance.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analyticsService;
    private final StudentService studentService;

    /**
     * Self-service endpoint: a logged-in student views their own five-level
     * performance analytics without needing admin privileges.
     */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<StudentAnalyticsDTO>> myAnalytics(Authentication authentication) {
        String email = authentication.getName();
        String studentCode = studentService.getByUserEmail(email).getStudentId();
        return ResponseEntity.ok(ApiResponse.ok(analyticsService.getStudentAnalytics(studentCode)));
    }

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<DashboardStatsDTO>> dashboard() {
        return ResponseEntity.ok(ApiResponse.ok(analyticsService.getDashboardStats()));
    }

    @GetMapping("/attendance")
    public ResponseEntity<ApiResponse<AttendanceAnalyticsDTO>> attendance(
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) Long divisionId,
            @RequestParam(required = false) Integer academicYear,
            @RequestParam(required = false) Integer semester) {
        return ResponseEntity.ok(ApiResponse.ok(
                analyticsService.getAttendanceAnalytics(departmentId, divisionId, academicYear, semester)));
    }

    @GetMapping("/marks")
    public ResponseEntity<ApiResponse<MarksAnalyticsDTO>> marks(
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) Long subjectId,
            @RequestParam(required = false) Long examId) {
        return ResponseEntity.ok(ApiResponse.ok(analyticsService.getMarksAnalytics(departmentId, subjectId, examId)));
    }

    @GetMapping("/performance")
    public ResponseEntity<ApiResponse<List<PerformanceDTO>>> performance(
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) Long divisionId) {
        return ResponseEntity.ok(ApiResponse.ok(analyticsService.getPerformanceAnalytics(departmentId, divisionId)));
    }

    @GetMapping("/attendance-vs-marks")
    public ResponseEntity<ApiResponse<AttendanceVsMarksDTO>> attendanceVsMarks(
            @RequestParam(required = false) Long departmentId) {
        return ResponseEntity.ok(ApiResponse.ok(analyticsService.getAttendanceVsMarks(departmentId)));
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<ApiResponse<StudentAnalyticsDTO>> studentAnalytics(@PathVariable String studentId) {
        return ResponseEntity.ok(ApiResponse.ok(analyticsService.getStudentAnalytics(studentId)));
    }
}
