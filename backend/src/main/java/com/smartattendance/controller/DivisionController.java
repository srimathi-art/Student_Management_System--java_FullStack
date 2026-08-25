package com.smartattendance.controller;

import com.smartattendance.dto.ApiResponse;
import com.smartattendance.dto.DivisionDTO;
import com.smartattendance.service.DivisionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/divisions")
@RequiredArgsConstructor
public class DivisionController {

    private final DivisionService divisionService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<DivisionDTO>>> getAll(
            @RequestParam(required = false) Long departmentId) {
        List<DivisionDTO> divisions = departmentId != null
                ? divisionService.getByDepartment(departmentId)
                : divisionService.getAll();
        return ResponseEntity.ok(ApiResponse.ok(divisions));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<DivisionDTO>> create(@Valid @RequestBody DivisionDTO dto) {
        return ResponseEntity.ok(ApiResponse.ok("Division created", divisionService.create(dto)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<DivisionDTO>> update(@PathVariable Long id, @RequestBody DivisionDTO dto) {
        return ResponseEntity.ok(ApiResponse.ok("Division updated", divisionService.update(id, dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        divisionService.delete(id);
        return ResponseEntity.ok(ApiResponse.ok("Division deleted", null));
    }
}
