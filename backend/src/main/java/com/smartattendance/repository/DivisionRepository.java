package com.smartattendance.repository;

import com.smartattendance.entity.Division;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DivisionRepository extends JpaRepository<Division, Long> {
    List<Division> findByDepartmentId(Long departmentId);
    boolean existsByNameIgnoreCaseAndDepartmentId(String name, Long departmentId);
}
