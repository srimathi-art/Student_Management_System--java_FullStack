package com.smartattendance.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Configurable attendance percentage bands.
 * Bound from application.properties keys prefixed with app.attendance.*
 */
@Component
@ConfigurationProperties(prefix = "app.attendance")
@Data
public class AttendanceThresholds {
    private double excellentThreshold = 90;
    private double goodThreshold = 80;
    private double warningThreshold = 75;

    public String classify(double attendancePercentage) {
        if (attendancePercentage >= excellentThreshold) return "Excellent";
        if (attendancePercentage >= goodThreshold) return "Good";
        if (attendancePercentage >= warningThreshold) return "Warning";
        return "Critical";
    }
}
