package com.education.fschool.repository;

import com.education.fschool.entity.TeacherClassSubject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface TeacherClassSubjectRepository extends JpaRepository<TeacherClassSubject, Long> {
    List<TeacherClassSubject> findByClazzId(Long classId);
    List<TeacherClassSubject> findByTeacherId(Long teacherId);
    boolean existsByClazzIdAndSubjectId(Long classId, Long subjectId);
    boolean existsByTeacherIdAndClazzIdAndSubjectId(Long teacherId, Long classId, Long subjectId);
    Optional<TeacherClassSubject> findByTeacherIdAndClazzIdAndSubjectId(Long teacherId, Long classId, Long subjectId);
}