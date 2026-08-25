package com.smartattendance.controller;

import com.smartattendance.dto.ApiResponse;
import com.smartattendance.dto.SubjectDTO;
import com.smartattendance.service.SubjectService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/subjects")
@RequiredArgsConstructor
public class SubjectController {

    private final SubjectService subjectService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<SubjectDTO>>> getAll() {
        return ResponseEntity.ok(ApiResponse.ok(subjectService.getAll()));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<SubjectDTO>> create(@Valid @RequestBody SubjectDTO dto) {
        return ResponseEntity.ok(ApiResponse.ok("Subject created", subjectService.create(dto)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<SubjectDTO>> update(@PathVariable Long id, @RequestBody SubjectDTO dto) {
        return ResponseEntity.ok(ApiResponse.ok("Subject updated", subjectService.update(id, dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        subjectService.delete(id);
        return ResponseEntity.ok(ApiResponse.ok("Subject deleted", null));
    }
}
