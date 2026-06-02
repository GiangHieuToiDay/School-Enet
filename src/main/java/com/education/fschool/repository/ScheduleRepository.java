package com.education.fschool.repository;

import com.education.fschool.entity.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ScheduleRepository extends JpaRepository<Schedule, Long> {
    List<Schedule> findByClazzId(Long classId);
    List<Schedule> findByTeacherId(Long teacherId);
    boolean existsByTeacherIdAndDayOfWeekAndTimeSlotId(Long teacherId, Integer dayOfWeek, Long timeSlotId);
    boolean existsByClazzIdAndDayOfWeekAndTimeSlotId(Long classId, Integer dayOfWeek, Long timeSlotId);
    boolean existsByRoomNameAndDayOfWeekAndTimeSlotId(String roomName, Integer dayOfWeek, Long timeSlotId);
    boolean existsByTeacherIdAndDayOfWeekAndTimeSlotIdAndIdNot(Long teacherId, Integer dayOfWeek, Long timeSlotId, Long excludeId);
    boolean existsByClazzIdAndDayOfWeekAndTimeSlotIdAndIdNot(Long classId, Integer dayOfWeek, Long timeSlotId, Long excludeId);
    boolean existsByRoomNameAndDayOfWeekAndTimeSlotIdAndIdNot(String roomName, Integer dayOfWeek, Long timeSlotId, Long excludeId);
    boolean existsByTimeSlotId(Long timeSlotId);
}