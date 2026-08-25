package com.smartattendance.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "attendance_sessions", uniqueConstraints = {
        @UniqueConstraint(columnNames = "session_date")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(name = "session_date", nullable = false, unique = true)
    private LocalDate sessionDate;

    @NotNull
    @Column(name = "is_working_day", nullable = false)
    private Boolean isWorkingDay;
}
