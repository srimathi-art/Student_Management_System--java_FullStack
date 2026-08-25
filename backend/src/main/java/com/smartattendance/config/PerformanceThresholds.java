package com.smartattendance.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Configurable five-level performance model thresholds.
 * Bound from application.properties keys prefixed with app.performance.*
 */
@Component
@ConfigurationProperties(prefix = "app.performance")
@Data
public class PerformanceThresholds {

    private double level5Attendance = 90;
    private double level5Marks = 85;

    private double level4Attendance = 85;
    private double level4Marks = 75;

    private double level3Attendance = 75;
    private double level3Marks = 60;

    private double level2Attendance = 70;
    private double level2Marks = 50;

    /**
     * Determine the performance level label given an attendance % and marks %.
     */
    public String classify(double attendancePct, double marksPct) {
        if (attendancePct >= level5Attendance && marksPct >= level5Marks) return "Level 5 - Excellent";
        if (attendancePct >= level4Attendance && marksPct >= level4Marks) return "Level 4 - Very Good";
        if (attendancePct >= level3Attendance && marksPct >= level3Marks) return "Level 3 - Good";
        if (attendancePct >= level2Attendance && marksPct >= level2Marks) return "Level 2 - Needs Improvement";
        return "Level 1 - At Risk";
    }

    public boolean isAtRisk(double attendancePct, double marksPct) {
        return classify(attendancePct, marksPct).startsWith("Level 1");
    }
}
