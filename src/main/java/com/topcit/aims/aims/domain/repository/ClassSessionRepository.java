package com.topcit.aims.aims.domain.repository;

import com.topcit.aims.aims.infrastructure.persistence.entity.ClassSessionJpaEntity;
import com.topcit.aims.aims.infrastructure.persistence.entity.SessionStatusEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ClassSessionRepository extends JpaRepository<ClassSessionJpaEntity, Long> {
    List<ClassSessionJpaEntity> findByTeacherIdOrderBySessionDateAsc(Long teacherId);
    @Query("SELECT s FROM ClassSessionJpaEntity s JOIN s.classEntity c JOIN c.students st WHERE st.id = :studentId ORDER BY s.sessionDate ASC")
    List<ClassSessionJpaEntity> findByStudentIdOrderBySessionDateAsc(@Param("studentId") Long studentId);
    List<ClassSessionJpaEntity> findByStatuss(SessionStatusEnum statuss);
    List<ClassSessionJpaEntity> findByTeacherIsNullOrderBySessionDateAsc();
    List<ClassSessionJpaEntity> findByClassEntityIdOrderBySessionDateAscStartTimeAsc(Long classId);
    List<ClassSessionJpaEntity> findByClassEntity_IdOrderBySessionDateAsc(Long classId);
    List<ClassSessionJpaEntity> findByStatussOrderBySessionDateAsc(SessionStatusEnum statuss);
    List<ClassSessionJpaEntity> findByClassEntity_IdAndStatuss(Long classId, SessionStatusEnum statuss);
}
