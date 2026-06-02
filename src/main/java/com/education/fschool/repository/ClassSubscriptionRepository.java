package com.education.fschool.repository;

import com.education.fschool.entity.ClassSubscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ClassSubscriptionRepository extends JpaRepository<ClassSubscription, Long> {
    List<ClassSubscription> findByClazzId(Long classId);
    List<ClassSubscription> findByStudentId(Long studentId);
    boolean existsByStudentIdAndClazzId(Long studentId, Long classId);
    boolean existsByClazzId(Long classId);
}