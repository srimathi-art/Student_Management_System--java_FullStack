package com.smartattendance.repository;

import com.smartattendance.entity.Subject;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SubjectRepository extends JpaRepository<Subject, Long> {
    List<Subject> findByDepartmentIdAndSemester(Long departmentId, Integer semester);
    Optional<Subject> findByCode(String code);
    boolean existsByCode(String code);
}
