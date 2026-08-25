package com.smartattendance.repository;

import com.smartattendance.entity.Marks;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MarksRepository extends JpaRepository<Marks, Long> {

    List<Marks> findByStudentId(Long studentId);

    Optional<Marks> findByStudentIdAndSubjectIdAndExamId(Long studentId, Long subjectId, Long examId);

    boolean existsByStudentIdAndSubjectIdAndExamId(Long studentId, Long subjectId, Long examId);

    @Query("SELECT AVG(m.marksObtained * 100.0 / m.exam.maxMarks) FROM Marks m WHERE m.student.id = :studentId")
    Double findAverageMarksPercentageByStudent(@Param("studentId") Long studentId);

    @Query("SELECT m.subject.name, AVG(m.marksObtained * 100.0 / m.exam.maxMarks) " +
           "FROM Marks m GROUP BY m.subject.name")
    List<Object[]> findSubjectWiseAverage();

    @Query("SELECT m.exam.name, AVG(m.marksObtained * 100.0 / m.exam.maxMarks) " +
           "FROM Marks m GROUP BY m.exam.name")
    List<Object[]> findExamWiseAverage();

    @Query("SELECT m.subject.name, AVG(m.marksObtained * 100.0 / m.exam.maxMarks) " +
           "FROM Marks m WHERE m.student.id = :studentId GROUP BY m.subject.name")
    List<Object[]> findSubjectWiseAverageForStudent(@Param("studentId") Long studentId);

    @Query("SELECT AVG(m.marksObtained * 100.0 / m.exam.maxMarks) FROM Marks m")
    Double findOverallAverageMarksPercentage();
}
