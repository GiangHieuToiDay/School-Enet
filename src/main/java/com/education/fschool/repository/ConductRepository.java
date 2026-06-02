package com.education.fschool.repository;

import com.education.fschool.entity.Conduct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ConductRepository extends JpaRepository<Conduct, Long> {
    List<Conduct> findByStudentId(Long studentId);
    List<Conduct> findByStudentIdAndAcademicYearId(Long studentId, Long academicYearId);
    Optional<Conduct> findByStudentIdAndAcademicYearIdAndSemester(Long studentId, Long academicYearId, Integer semester);
    boolean existsByStudentIdAndAcademicYearIdAndSemester(Long studentId, Long academicYearId, Integer semester);
}
