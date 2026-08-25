package com.smartattendance.controller;

import com.smartattendance.dto.ApiResponse;
import com.smartattendance.dto.StudentCreateRequest;
import com.smartattendance.dto.StudentDTO;
import com.smartattendance.dto.StudentUpdateRequest;
import com.smartattendance.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<StudentDTO>>> getAll(
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) Long divisionId,
            @RequestParam(required = false) Integer academicYear,
            @RequestParam(required = false) Integer semester) {
        return ResponseEntity.ok(ApiResponse.ok(
                studentService.getAll(departmentId, divisionId, academicYear, semester)));
    }

    /**
     * Self-service endpoint: a logged-in student fetches their own profile
     * using the email embedded in their JWT - never another student's data.
     */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<StudentDTO>> getMyProfile(Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.ok(ApiResponse.ok(studentService.getByUserEmail(email)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<StudentDTO>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(studentService.getById(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<StudentDTO>> create(@Valid @RequestBody StudentCreateRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Student created", studentService.create(request)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<StudentDTO>> update(@PathVariable Long id,
                                                           @Valid @RequestBody StudentUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Student updated", studentService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        studentService.delete(id);
        return ResponseEntity.ok(ApiResponse.ok("Student deleted", null));
    }
}
