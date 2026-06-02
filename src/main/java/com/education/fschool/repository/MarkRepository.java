package com.education.fschool.repository;

import com.education.fschool.entity.Mark;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MarkRepository extends JpaRepository<Mark, Long> {
    List<Mark> findByStudentId(Long studentId);
    List<Mark> findByStudentIdAndSubjectId(Long studentId, Long subjectId);
    List<Mark> findByStudentIdAndAcademicYearIdAndSemester(Long studentId, Long yearId, Integer semester);
    List<Mark> findByStudentIdAndAcademicYearId(Long studentId, Long yearId);
    List<Mark> findByClazzIdAndSubjectIdAndSemester(Long classId, Long subjectId, Integer semester);
    boolean existsByStudentIdAndSubjectIdAndSemesterAndAcademicYearIdAndMarkType(
            Long studentId, Long subjectId, Integer semester, Long yearId, String markType);
}