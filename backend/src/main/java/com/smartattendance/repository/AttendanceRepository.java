package com.smartattendance.repository;

import com.smartattendance.entity.Attendance;
import com.smartattendance.entity.AttendanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    Optional<Attendance> findByStudentIdAndAttendanceDate(Long studentId, LocalDate date);

    boolean existsByStudentIdAndAttendanceDate(Long studentId, LocalDate date);

    List<Attendance> findByStudentIdOrderByAttendanceDateDesc(Long studentId);

    long countByAttendanceDateAndStatus(LocalDate date, AttendanceStatus status);

    long countByStudentIdAndStatus(Long studentId, AttendanceStatus status);

    long countByStudentId(Long studentId);

    @Query("SELECT a.attendanceDate, COUNT(a) FROM Attendance a WHERE a.status = 'PRESENT' " +
           "AND a.attendanceDate BETWEEN :from AND :to GROUP BY a.attendanceDate ORDER BY a.attendanceDate")
    List<Object[]> findDailyPresentCounts(@Param("from") LocalDate from, @Param("to") LocalDate to);

    @Query("SELECT a.student.department.name, COUNT(a) FROM Attendance a WHERE a.status = 'PRESENT' " +
           "GROUP BY a.student.department.name")
    List<Object[]> findPresentCountByDepartment();

    @Query("SELECT a.student.division.name, COUNT(a) FROM Attendance a WHERE a.status = 'PRESENT' " +
           "GROUP BY a.student.division.name")
    List<Object[]> findPresentCountByDivision();

    @Query("SELECT COUNT(DISTINCT a.student.id) FROM Attendance a WHERE a.attendanceDate = :date AND a.status = 'PRESENT'")
    long countDistinctPresentStudentsOnDate(@Param("date") LocalDate date);
}
