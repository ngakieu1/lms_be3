package com.topcit.aims.aims.domain.repository;

import com.topcit.aims.aims.infrastructure.persistence.entity.AvailabilityStatus;
import com.topcit.aims.aims.infrastructure.persistence.entity.TeacherAvailabilityJpaEntity;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

public interface TeacherAvailabilityRepository extends JpaRepository<TeacherAvailabilityJpaEntity, Long> {
    List<TeacherAvailabilityJpaEntity> findByTeacherId(Long teacherId);
    List<TeacherAvailabilityJpaEntity> findByStatus(AvailabilityStatus status);
    @Query("SELECT COUNT(t) > 0 FROM TeacherAvailabilityJpaEntity t " +
            "WHERE t.teacher.id = :teacherId AND t.dayOfWeek = :dayOfWeek " +
            "AND t.status = 'ACTIVE' " +
            "AND t.startTime < :newEndTime AND t.endTime > :newStartTime")
    boolean existsOverlapSlot(
            @Param("teacherId") Long teacherId,
            @Param("dayOfWeek") DayOfWeek dayOfWeek,
            @Param("newStartTime") LocalTime newStartTime,
            @Param("newEndTime") LocalTime newEndTime
    );
    @Transactional
    void deleteByTeacherId(Long teacherId);
}
