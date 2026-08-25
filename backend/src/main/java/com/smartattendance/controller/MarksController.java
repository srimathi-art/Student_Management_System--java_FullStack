package com.smartattendance.controller;

import com.smartattendance.dto.ApiResponse;
import com.smartattendance.dto.MarksCreateRequest;
import com.smartattendance.dto.MarksDTO;
import com.smartattendance.dto.MarksUpdateRequest;
import com.smartattendance.service.MarksService;
import com.smartattendance.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/marks")
@RequiredArgsConstructor
public class MarksController {

    private final MarksService marksService;
    private final StudentService studentService;

    @GetMapping("/student/{studentId}")
    public ResponseEntity<ApiResponse<List<MarksDTO>>> getByStudent(@PathVariable String studentId) {
        return ResponseEntity.ok(ApiResponse.ok(marksService.getByStudentCode(studentId)));
    }

    /**
     * Self-service endpoint: logged-in student views their own marks only.
     */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<List<MarksDTO>>> getMyMarks(Authentication authentication) {
        String email = authentication.getName();
        String studentCode = studentService.getByUserEmail(email).getStudentId();
        return ResponseEntity.ok(ApiResponse.ok(marksService.getByStudentCode(studentCode)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<MarksDTO>> create(@Valid @RequestBody MarksCreateRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Marks recorded", marksService.create(request)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<MarksDTO>> update(@PathVariable Long id,
                                                         @Valid @RequestBody MarksUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Marks updated", marksService.update(id, request)));
    }
}
