package com.smartattendance.controller;

import com.smartattendance.dto.ApiResponse;
import com.smartattendance.dto.ExamDTO;
import com.smartattendance.service.ExamService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/exams")
@RequiredArgsConstructor
public class ExamController {

    private final ExamService examService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ExamDTO>>> getAll() {
        return ResponseEntity.ok(ApiResponse.ok(examService.getAll()));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ExamDTO>> create(@Valid @RequestBody ExamDTO dto) {
        return ResponseEntity.ok(ApiResponse.ok("Exam created", examService.create(dto)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ExamDTO>> update(@PathVariable Long id, @RequestBody ExamDTO dto) {
        return ResponseEntity.ok(ApiResponse.ok("Exam updated", examService.update(id, dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        examService.delete(id);
        return ResponseEntity.ok(ApiResponse.ok("Exam deleted", null));
    }
}
