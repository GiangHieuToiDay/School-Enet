package com.education.fschool.repository;

import com.education.fschool.entity.ParentStudent;
import com.education.fschool.entity.ParentStudent.ParentStudentId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ParentStudentRepository extends JpaRepository<ParentStudent, ParentStudentId> {
    List<ParentStudent> findByParentId(Long parentId);
    List<ParentStudent> findByStudentId(Long studentId);
    Optional<ParentStudent> findByStudentIdAndIsPrimary(Long studentId, Boolean isPrimary);
    long countByStudentId(Long studentId);
}