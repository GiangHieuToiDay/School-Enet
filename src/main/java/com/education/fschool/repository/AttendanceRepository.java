package com.education.fschool.repository;

import com.education.fschool.entity.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    List<Attendance> findByClazzIdAndDate(Long classId, LocalDate date);
    List<Attendance> findByStudentId(Long studentId);
    List<Attendance> findByStudentIdAndClazzIdAndDateBetween(Long studentId, Long classId, LocalDate from, LocalDate to);
    List<Attendance> findByClazzIdAndDateBetween(Long classId, LocalDate from, LocalDate to);
    Optional<Attendance> findByStudentIdAndClazzIdAndDateAndTimeSlotId(Long studentId, Long classId, LocalDate date, Long timeSlotId);
    boolean existsByStudentIdAndClazzIdAndDateAndTimeSlotId(Long studentId, Long classId, LocalDate date, Long timeSlotId);
    boolean existsByStudentIdAndClazzIdAndDateAndTimeSlotIdAndIdNot(Long studentId, Long classId, LocalDate date, Long timeSlotId, Long id);
    boolean existsByTimeSlotId(Long timeSlotId);
}