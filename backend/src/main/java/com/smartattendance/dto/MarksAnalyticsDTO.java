package com.smartattendance.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MarksAnalyticsDTO {
    private double overallAverageMarksPercentage;
    private List<NameValueDTO> subjectWiseAverage;
    private List<NameValueDTO> examWiseAverage;
    private List<NameValueDTO> performanceDistribution; // count of students per performance level
    private List<TopStudentDTO> topPerformers;
    private List<TopStudentDTO> atRiskStudents;
}
