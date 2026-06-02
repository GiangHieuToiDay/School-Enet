package com.education.fschool.repository;

import com.education.fschool.entity.TimeSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TimeSlotRepository extends JpaRepository<TimeSlot, Long> {
    List<TimeSlot> findBySchoolId(Long schoolId);
    boolean existsBySchoolIdAndSlotNumberAndSession(Long schoolId, Integer slotNumber, String session);
}