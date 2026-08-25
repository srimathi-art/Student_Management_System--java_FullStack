package com.smartattendance.repository;

import com.smartattendance.entity.AttendanceSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface AttendanceSessionRepository extends JpaRepository<AttendanceSession, Long> {
    Optional<AttendanceSession> findBySessionDate(LocalDate sessionDate);
    long countByIsWorkingDayTrue();
}
