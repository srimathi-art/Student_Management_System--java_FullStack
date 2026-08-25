package com.smartattendance.service.impl;

import com.smartattendance.config.AttendanceThresholds;
import com.smartattendance.config.PerformanceThresholds;
import com.smartattendance.dto.*;
import com.smartattendance.entity.AttendanceStatus;
import com.smartattendance.entity.Student;
import com.smartattendance.exception.StudentNotFoundException;
import com.smartattendance.repository.*;
import com.smartattendance.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AnalyticsServiceImpl implements AnalyticsService {

    private final StudentRepository studentRepository;
    private final AttendanceRepository attendanceRepository;
    private final AttendanceSessionRepository attendanceSessionRepository;
    private final MarksRepository marksRepository;
    private final AttendanceThresholds attendanceThresholds;
    private final PerformanceThresholds performanceThresholds;

    private static final DateTimeFormatter DAY_FMT = DateTimeFormatter.ofPattern("dd MMM");
    private static final DateTimeFormatter MONTH_FMT = DateTimeFormatter.ofPattern("MMM yyyy");

    // =====================================================================
    // DASHBOARD
    // =====================================================================
    @Override
    public DashboardStatsDTO getDashboardStats() {
        long totalStudents = studentRepository.count();
        LocalDate today = LocalDate.now();

        long presentToday = attendanceRepository.countByAttendanceDateAndStatus(today, AttendanceStatus.PRESENT);
        long absentToday = Math.max(totalStudents - presentToday, 0);
        double attendancePctToday = totalStudents == 0 ? 0 : (presentToday * 100.0 / totalStudents);

        Double avgMarks = marksRepository.findOverallAverageMarksPercentage();
        double averageMarksPercentage = avgMarks != null ? round(avgMarks) : 0;

        List<Student> allStudents = studentRepository.findAll();
        long studentsBelowThreshold = 0;
        long studentsAtRisk = 0;
        List<TopStudentDTO> ranked = new ArrayList<>();

        for (Student s : allStudents) {
            double attendancePct = computeAttendancePercentage(s.getId());
            double marksPct = computeAverageMarksPercentage(s.getId());

            if (attendancePct < attendanceThresholds.getWarningThreshold()) {
                studentsBelowThreshold++;
            }
            if (performanceThresholds.isAtRisk(attendancePct, marksPct)) {
                studentsAtRisk++;
            }
            ranked.add(TopStudentDTO.builder()
                    .studentId(s.getStudentId())
                    .name(s.getUser().getName())
                    .averageMarksPercentage(round(marksPct))
                    .attendancePercentage(round(attendancePct))
                    .build());
        }

        List<TopStudentDTO> topPerformers = ranked.stream()
                .sorted(Comparator.comparingDouble(TopStudentDTO::getAverageMarksPercentage).reversed())
                .limit(5)
                .collect(Collectors.toList());

        return DashboardStatsDTO.builder()
                .totalStudents(totalStudents)
                .presentToday(presentToday)
                .absentToday(absentToday)
                .attendancePercentageToday(round(attendancePctToday))
                .averageMarksPercentage(averageMarksPercentage)
                .studentsBelowThreshold(studentsBelowThreshold)
                .studentsAtRisk(studentsAtRisk)
                .topPerformers(topPerformers)
                .build();
    }

    // =====================================================================
    // ATTENDANCE ANALYTICS
    // =====================================================================
    @Override
    public AttendanceAnalyticsDTO getAttendanceAnalytics(Long departmentId, Long divisionId,
                                                          Integer academicYear, Integer semester) {

        List<Student> students = studentRepository
                .findAll(com.smartattendance.specification.StudentSpecification
                        .withFilters(departmentId, divisionId, academicYear, semester));

        double overallAttendancePct = students.isEmpty() ? 0 :
                students.stream().mapToDouble(s -> computeAttendancePercentage(s.getId())).average().orElse(0);

        // Daily trend - last 14 days
        LocalDate to = LocalDate.now();
        LocalDate from = to.minusDays(13);
        List<Object[]> dailyRaw = attendanceRepository.findDailyPresentCounts(from, to);
        List<NameValueDTO> dailyTrend = dailyRaw.stream()
                .map(row -> NameValueDTO.builder()
                        .label(((LocalDate) row[0]).format(DAY_FMT))
                        .value(((Number) row[1]).doubleValue())
                        .build())
                .collect(Collectors.toList());

        // Weekly trend - group daily into weeks (last 8 weeks)
        List<NameValueDTO> weeklyTrend = buildWeeklyTrend();

        // Monthly trend - last 6 months
        List<NameValueDTO> monthlyTrend = buildMonthlyTrend();

        // Department-wise
        List<Object[]> deptRaw = attendanceRepository.findPresentCountByDepartment();
        List<NameValueDTO> departmentWise = deptRaw.stream()
                .map(row -> NameValueDTO.builder().label((String) row[0]).value(((Number) row[1]).doubleValue()).build())
                .collect(Collectors.toList());

        // Division-wise
        List<Object[]> divRaw = attendanceRepository.findPresentCountByDivision();
        List<NameValueDTO> divisionWise = divRaw.stream()
                .map(row -> NameValueDTO.builder().label((String) row[0]).value(((Number) row[1]).doubleValue()).build())
                .collect(Collectors.toList());

        // Semester-wise (computed in-memory since it's a simple attribute)
        Map<Integer, List<Student>> bySemester = students.stream()
                .collect(Collectors.groupingBy(Student::getSemester));
        List<NameValueDTO> semesterWise = bySemester.entrySet().stream()
                .map(e -> NameValueDTO.builder()
                        .label("Semester " + e.getKey())
                        .value(round(e.getValue().stream().mapToDouble(s -> computeAttendancePercentage(s.getId())).average().orElse(0)))
                        .build())
                .sorted(Comparator.comparing(NameValueDTO::getLabel))
                .collect(Collectors.toList());

        // Low attendance students
        List<StudentAttendanceSummaryDTO> lowAttendance = students.stream()
                .map(s -> {
                    double pct = computeAttendancePercentage(s.getId());
                    long present = attendanceRepository.countByStudentIdAndStatus(s.getId(), AttendanceStatus.PRESENT);
                    long total = attendanceRepository.countByStudentId(s.getId());
                    return StudentAttendanceSummaryDTO.builder()
                            .studentId(s.getStudentId())
                            .name(s.getUser().getName())
                            .presentDays(present)
                            .totalWorkingDays(total)
                            .attendancePercentage(round(pct))
                            .status(attendanceThresholds.classify(pct))
                            .build();
                })
                .filter(dto -> dto.getAttendancePercentage() < attendanceThresholds.getWarningThreshold())
                .sorted(Comparator.comparingDouble(StudentAttendanceSummaryDTO::getAttendancePercentage))
                .collect(Collectors.toList());

        String lowestDept = departmentWise.stream()
                .min(Comparator.comparingDouble(NameValueDTO::getValue))
                .map(NameValueDTO::getLabel).orElse("N/A");
        String lowestDiv = divisionWise.stream()
                .min(Comparator.comparingDouble(NameValueDTO::getValue))
                .map(NameValueDTO::getLabel).orElse("N/A");

        return AttendanceAnalyticsDTO.builder()
                .overallAttendancePercentage(round(overallAttendancePct))
                .dailyTrend(dailyTrend)
                .weeklyTrend(weeklyTrend)
                .monthlyTrend(monthlyTrend)
                .departmentWise(departmentWise)
                .divisionWise(divisionWise)
                .semesterWise(semesterWise)
                .lowAttendanceStudents(lowAttendance)
                .lowestAttendanceDepartment(lowestDept)
                .lowestAttendanceDivision(lowestDiv)
                .build();
    }

    private List<NameValueDTO> buildWeeklyTrend() {
        LocalDate to = LocalDate.now();
        List<NameValueDTO> result = new ArrayList<>();
        for (int w = 7; w >= 0; w--) {
            LocalDate weekEnd = to.minusWeeks(w);
            LocalDate weekStart = weekEnd.minusDays(6);
            List<Object[]> raw = attendanceRepository.findDailyPresentCounts(weekStart, weekEnd);
            double total = raw.stream().mapToDouble(r -> ((Number) r[1]).doubleValue()).sum();
            result.add(NameValueDTO.builder()
                    .label("Week " + (8 - w))
                    .value(total)
                    .build());
        }
        return result;
    }

    private List<NameValueDTO> buildMonthlyTrend() {
        LocalDate to = LocalDate.now();
        List<NameValueDTO> result = new ArrayList<>();
        for (int m = 5; m >= 0; m--) {
            LocalDate monthDate = to.minusMonths(m);
            LocalDate monthStart = monthDate.withDayOfMonth(1);
            LocalDate monthEnd = monthStart.plusMonths(1).minusDays(1);
            List<Object[]> raw = attendanceRepository.findDailyPresentCounts(monthStart, monthEnd);
            double total = raw.stream().mapToDouble(r -> ((Number) r[1]).doubleValue()).sum();
            result.add(NameValueDTO.builder()
                    .label(monthDate.format(MONTH_FMT))
                    .value(total)
                    .build());
        }
        return result;
    }

    // =====================================================================
    // MARKS ANALYTICS
    // =====================================================================
    @Override
    public MarksAnalyticsDTO getMarksAnalytics(Long departmentId, Long subjectId, Long examId) {
        Double overallAvg = marksRepository.findOverallAverageMarksPercentage();

        List<NameValueDTO> subjectWise = marksRepository.findSubjectWiseAverage().stream()
                .map(row -> NameValueDTO.builder()
                        .label((String) row[0])
                        .value(round(((Number) row[1]).doubleValue()))
                        .build())
                .collect(Collectors.toList());

        List<NameValueDTO> examWise = marksRepository.findExamWiseAverage().stream()
                .map(row -> NameValueDTO.builder()
                        .label((String) row[0])
                        .value(round(((Number) row[1]).doubleValue()))
                        .build())
                .collect(Collectors.toList());

        List<Student> allStudents = studentRepository.findAll();
        Map<String, Long> distribution = new LinkedHashMap<>();
        distribution.put("Level 5 - Excellent", 0L);
        distribution.put("Level 4 - Very Good", 0L);
        distribution.put("Level 3 - Good", 0L);
        distribution.put("Level 2 - Needs Improvement", 0L);
        distribution.put("Level 1 - At Risk", 0L);

        List<TopStudentDTO> ranked = new ArrayList<>();
        for (Student s : allStudents) {
            double attendancePct = computeAttendancePercentage(s.getId());
            double marksPct = computeAverageMarksPercentage(s.getId());
            String level = performanceThresholds.classify(attendancePct, marksPct);
            distribution.merge(level, 1L, Long::sum);
            ranked.add(TopStudentDTO.builder()
                    .studentId(s.getStudentId())
                    .name(s.getUser().getName())
                    .averageMarksPercentage(round(marksPct))
                    .attendancePercentage(round(attendancePct))
                    .build());
        }

        List<NameValueDTO> performanceDistribution = distribution.entrySet().stream()
                .map(e -> NameValueDTO.builder().label(e.getKey()).value(e.getValue()).build())
                .collect(Collectors.toList());

        List<TopStudentDTO> topPerformers = ranked.stream()
                .sorted(Comparator.comparingDouble(TopStudentDTO::getAverageMarksPercentage).reversed())
                .limit(5).collect(Collectors.toList());

        List<TopStudentDTO> atRisk = ranked.stream()
                .filter(t -> performanceThresholds.isAtRisk(t.getAttendancePercentage(), t.getAverageMarksPercentage()))
                .sorted(Comparator.comparingDouble(TopStudentDTO::getAverageMarksPercentage))
                .collect(Collectors.toList());

        return MarksAnalyticsDTO.builder()
                .overallAverageMarksPercentage(overallAvg != null ? round(overallAvg) : 0)
                .subjectWiseAverage(subjectWise)
                .examWiseAverage(examWise)
                .performanceDistribution(performanceDistribution)
                .topPerformers(topPerformers)
                .atRiskStudents(atRisk)
                .build();
    }

    // =====================================================================
    // FIVE-LEVEL PERFORMANCE ANALYTICS
    // =====================================================================
    @Override
    public List<PerformanceDTO> getPerformanceAnalytics(Long departmentId, Long divisionId) {
        List<Student> students = studentRepository
                .findAll(com.smartattendance.specification.StudentSpecification
                        .withFilters(departmentId, divisionId, null, null));

        return students.stream().map(s -> {
            double attendancePct = computeAttendancePercentage(s.getId());
            double marksPct = computeAverageMarksPercentage(s.getId());
            String level = performanceThresholds.classify(attendancePct, marksPct);
            return PerformanceDTO.builder()
                    .studentId(s.getStudentId())
                    .name(s.getUser().getName())
                    .attendancePercentage(round(attendancePct))
                    .averageMarksPercentage(round(marksPct))
                    .performanceLevel(level)
                    .riskStatus(level.startsWith("Level 1") ? "At Risk" : "Safe")
                    .build();
        }).collect(Collectors.toList());
    }

    // =====================================================================
    // ATTENDANCE VS MARKS CORRELATION
    // =====================================================================
    @Override
    public AttendanceVsMarksDTO getAttendanceVsMarks(Long departmentId) {
        List<Student> students = studentRepository
                .findAll(com.smartattendance.specification.StudentSpecification
                        .withFilters(departmentId, null, null, null));

        List<ScatterPointDTO> points = new ArrayList<>();
        double[] attendanceArr = new double[students.size()];
        double[] marksArr = new double[students.size()];

        for (int i = 0; i < students.size(); i++) {
            Student s = students.get(i);
            double attendancePct = computeAttendancePercentage(s.getId());
            double marksPct = computeAverageMarksPercentage(s.getId());
            attendanceArr[i] = attendancePct;
            marksArr[i] = marksPct;
            points.add(ScatterPointDTO.builder()
                    .studentId(s.getStudentId())
                    .name(s.getUser().getName())
                    .attendancePercentage(round(attendancePct))
                    .marksPercentage(round(marksPct))
                    .build());
        }

        double correlation = pearsonCorrelation(attendanceArr, marksArr);
        String interpretation;
        double absCorr = Math.abs(correlation);
        if (Double.isNaN(correlation)) {
            interpretation = "Not enough data to determine a correlation.";
        } else if (absCorr >= 0.7) {
            interpretation = "Strong positive relationship: higher attendance tends to align with higher marks.";
        } else if (absCorr >= 0.4) {
            interpretation = "Moderate relationship between attendance and marks.";
        } else {
            interpretation = "Weak or no clear relationship between attendance and marks in this dataset.";
        }

        return AttendanceVsMarksDTO.builder()
                .points(points)
                .correlationCoefficient(Double.isNaN(correlation) ? 0 : round(correlation))
                .interpretation(interpretation)
                .build();
    }

    // =====================================================================
    // STUDENT-LEVEL ANALYTICS
    // =====================================================================
    @Override
    public StudentAnalyticsDTO getStudentAnalytics(String studentCode) {
        Student student = studentRepository.findByStudentId(studentCode)
                .orElseThrow(() -> new StudentNotFoundException("Student not found with student ID: " + studentCode));

        long presentDays = attendanceRepository.countByStudentIdAndStatus(student.getId(), AttendanceStatus.PRESENT);
        long totalDays = attendanceRepository.countByStudentId(student.getId());
        long absentDays = Math.max(totalDays - presentDays, 0);
        double attendancePct = totalDays == 0 ? 0 : (presentDays * 100.0 / totalDays);

        double marksPct = computeAverageMarksPercentage(student.getId());

        List<NameValueDTO> subjectWiseMarks = marksRepository.findSubjectWiseAverageForStudent(student.getId())
                .stream()
                .map(row -> NameValueDTO.builder().label((String) row[0]).value(round(((Number) row[1]).doubleValue())).build())
                .collect(Collectors.toList());

        List<AttendanceRecordDTO> history = attendanceRepository
                .findByStudentIdOrderByAttendanceDateDesc(student.getId()).stream()
                .map(a -> AttendanceRecordDTO.builder()
                        .id(a.getId())
                        .studentId(student.getStudentId())
                        .studentName(student.getUser().getName())
                        .attendanceDate(a.getAttendanceDate())
                        .scanTime(a.getScanTime())
                        .status(a.getStatus().name())
                        .build())
                .collect(Collectors.toList());

        String level = performanceThresholds.classify(attendancePct, marksPct);

        return StudentAnalyticsDTO.builder()
                .studentId(student.getStudentId())
                .name(student.getUser().getName())
                .totalWorkingDays(totalDays)
                .presentDays(presentDays)
                .absentDays(absentDays)
                .attendancePercentage(round(attendancePct))
                .averageMarks(round(marksPct))
                .subjectWiseMarks(subjectWiseMarks)
                .attendanceHistory(history)
                .performanceLevel(level)
                .riskStatus(level.startsWith("Level 1") ? "At Risk" : "Safe")
                .build();
    }

    // =====================================================================
    // HELPERS
    // =====================================================================
    private double computeAttendancePercentage(Long studentId) {
        long total = attendanceRepository.countByStudentId(studentId);
        if (total == 0) return 0;
        long present = attendanceRepository.countByStudentIdAndStatus(studentId, AttendanceStatus.PRESENT);
        return (present * 100.0) / total;
    }

    private double computeAverageMarksPercentage(Long studentId) {
        Double avg = marksRepository.findAverageMarksPercentageByStudent(studentId);
        return avg != null ? avg : 0;
    }

    private double pearsonCorrelation(double[] x, double[] y) {
        int n = x.length;
        if (n < 2) return Double.NaN;

        double meanX = Arrays.stream(x).average().orElse(0);
        double meanY = Arrays.stream(y).average().orElse(0);

        double numerator = 0, sumSqX = 0, sumSqY = 0;
        for (int i = 0; i < n; i++) {
            double dx = x[i] - meanX;
            double dy = y[i] - meanY;
            numerator += dx * dy;
            sumSqX += dx * dx;
            sumSqY += dy * dy;
        }
        double denominator = Math.sqrt(sumSqX * sumSqY);
        if (denominator == 0) return Double.NaN;
        return numerator / denominator;
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
