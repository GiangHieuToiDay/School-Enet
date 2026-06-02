package com.education.fschool.repository;

import com.education.fschool.entity.Clazz;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ClazzRepository extends JpaRepository<Clazz, Long> {
    List<Clazz> findBySchoolId(Long schoolId);
    Optional<Clazz> findByHomeroomTeacherId(Long teacherId);
    boolean existsByNameAndSchoolIdAndAcademicYearId(String name, Long schoolId, Long academicYearId);
}