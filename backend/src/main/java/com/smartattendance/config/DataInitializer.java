package com.smartattendance.config;

import com.smartattendance.entity.*;
import com.smartattendance.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Random;

/**
 * Seeds the database with sample departments, divisions, subjects, exams,
 * an admin account, student accounts, attendance sessions/records and marks -
 * but only when the database is empty, so restarts never duplicate data.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final DivisionRepository divisionRepository;
    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;
    private final ExamRepository examRepository;
    private final MarksRepository marksRepository;
    private final AttendanceSessionRepository attendanceSessionRepository;
    private final AttendanceRepository attendanceRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            log.info("Database already contains data - skipping seed step.");
            return;
        }

        log.info("Seeding sample data for Smart Attendance & Academic Analytics System...");

        // ---- Admin account ----
        User admin = User.builder()
                .name("System Administrator")
                .email("admin@example.com")
                .password(passwordEncoder.encode("Admin@123"))
                .role(Role.ADMIN)
                .build();
        userRepository.save(admin);

        // ---- Departments ----
        Department it = departmentRepository.save(Department.builder().name("Information Technology").build());
        Department cse = departmentRepository.save(Department.builder().name("Computer Science").build());
        Department ece = departmentRepository.save(Department.builder().name("Electronics and Communication").build());
        Department mech = departmentRepository.save(Department.builder().name("Mechanical").build());
        Department civil = departmentRepository.save(Department.builder().name("Civil").build());

        // ---- Divisions (A, B for IT; A for others) ----
        Division itA = divisionRepository.save(Division.builder().name("A").department(it).build());
        Division itB = divisionRepository.save(Division.builder().name("B").department(it).build());
        divisionRepository.save(Division.builder().name("A").department(cse).build());
        divisionRepository.save(Division.builder().name("A").department(ece).build());
        divisionRepository.save(Division.builder().name("A").department(mech).build());
        divisionRepository.save(Division.builder().name("A").department(civil).build());

        // ---- Subjects for IT, semester 5 ----
        Subject dbms = subjectRepository.save(Subject.builder().code("IT501").name("Database Management Systems").department(it).semester(5).build());
        Subject cn = subjectRepository.save(Subject.builder().code("IT502").name("Computer Networks").department(it).semester(5).build());
        Subject java = subjectRepository.save(Subject.builder().code("IT503").name("Java Programming").department(it).semester(5).build());
        List<Subject> itSubjects = List.of(dbms, cn, java);

        // ---- Exams ----
        Exam ia1 = examRepository.save(Exam.builder().name("Internal Assessment 1").examDate(LocalDate.now().minusDays(60)).maxMarks(20).build());
        Exam ia2 = examRepository.save(Exam.builder().name("Internal Assessment 2").examDate(LocalDate.now().minusDays(30)).maxMarks(20).build());
        Exam model = examRepository.save(Exam.builder().name("Model Examination").examDate(LocalDate.now().minusDays(10)).maxMarks(50).build());
        List<Exam> exams = List.of(ia1, ia2, model);

        // ---- Students (IT2025001 - IT2025005) ----
        Random random = new Random(42);
        Student[] students = new Student[5];
        for (int i = 1; i <= 5; i++) {
            String studentIdCode = String.format("IT202500%d", i);
            String email = "student" + i + "@example.com";
            User studentUser = User.builder()
                    .name(sampleName(i))
                    .email(email)
                    .password(passwordEncoder.encode("Student@123"))
                    .role(Role.STUDENT)
                    .build();
            userRepository.save(studentUser);

            Student student = Student.builder()
                    .user(studentUser)
                    .studentId(studentIdCode)
                    .rollNumber("R" + (1000 + i))
                    .department(it)
                    .division(i % 2 == 0 ? itB : itA)
                    .academicYear(2026)
                    .semester(5)
                    .phone("90000000" + i)
                    .address("Chennai, Tamil Nadu")
                    .build();
            students[i - 1] = studentRepository.save(student);
        }

        // ---- Attendance sessions + records for the last 30 working days ----
        LocalDate today = LocalDate.now();
        int daysBack = 0;
        int sessionsCreated = 0;
        while (sessionsCreated < 30) {
            LocalDate date = today.minusDays(daysBack);
            daysBack++;
            boolean isWorkingDay = date.getDayOfWeek().getValue() < 6; // Mon-Fri
            if (!isWorkingDay) continue;

            attendanceSessionRepository.save(
                    AttendanceSession.builder().sessionDate(date).isWorkingDay(true).build());

            for (Student s : students) {
                // Vary attendance likelihood per student to create realistic analytics
                double presentChance = 0.7 + (0.06 * indexOf(students, s));
                boolean present = random.nextDouble() < Math.min(presentChance, 0.98);
                Attendance attendance = Attendance.builder()
                        .student(s)
                        .attendanceDate(date)
                        .scanTime(present ? date.atTime(9, random.nextInt(30)) : null)
                        .status(present ? AttendanceStatus.PRESENT : AttendanceStatus.ABSENT)
                        .build();
                attendanceRepository.save(attendance);
            }
            sessionsCreated++;
        }

        // ---- Marks for each student, subject, exam ----
        for (Student s : students) {
            double baseSkill = 40 + indexOf(students, s) * 12 + random.nextInt(10);
            for (Subject subj : itSubjects) {
                for (Exam exam : exams) {
                    double variance = random.nextInt(10) - 5;
                    double pct = Math.max(20, Math.min(98, baseSkill + variance));
                    double marksObtained = Math.round((pct / 100.0) * exam.getMaxMarks() * 10.0) / 10.0;
                    marksRepository.save(Marks.builder()
                            .student(s)
                            .subject(subj)
                            .exam(exam)
                            .marksObtained(marksObtained)
                            .build());
                }
            }
        }

        log.info("Seed data created: 1 admin, 5 departments, 6 divisions, 3 subjects, 3 exams, 5 students, " +
                "{} attendance sessions, marks records.", sessionsCreated);
        log.info("Admin login -> email: admin@example.com | password: Admin@123");
        log.info("Sample student login -> email: student1@example.com | password: Student@123");
    }

    private int indexOf(Student[] arr, Student target) {
        for (int i = 0; i < arr.length; i++) {
            if (arr[i].equals(target)) return i;
        }
        return 0;
    }

    private String sampleName(int i) {
        return switch (i) {
            case 1 -> "Srimathi";
            case 2 -> "Arjun Kumar";
            case 3 -> "Divya Priya";
            case 4 -> "Karthik Raja";
            case 5 -> "Meena Sundari";
            default -> "Student " + i;
        };
    }
}
