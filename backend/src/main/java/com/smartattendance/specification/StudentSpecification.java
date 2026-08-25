package com.smartattendance.specification;

import com.smartattendance.entity.Student;
import org.springframework.data.jpa.domain.Specification;

public class StudentSpecification {

    public static Specification<Student> withFilters(Long departmentId, Long divisionId,
                                                       Integer academicYear, Integer semester) {
        return (root, query, cb) -> {
            var predicates = cb.conjunction();

            if (departmentId != null) {
                predicates = cb.and(predicates, cb.equal(root.get("department").get("id"), departmentId));
            }
            if (divisionId != null) {
                predicates = cb.and(predicates, cb.equal(root.get("division").get("id"), divisionId));
            }
            if (academicYear != null) {
                predicates = cb.and(predicates, cb.equal(root.get("academicYear"), academicYear));
            }
            if (semester != null) {
                predicates = cb.and(predicates, cb.equal(root.get("semester"), semester));
            }
            return predicates;
        };
    }
}
