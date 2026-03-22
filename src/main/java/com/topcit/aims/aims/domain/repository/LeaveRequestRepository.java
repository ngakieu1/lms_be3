package com.topcit.aims.aims.domain.repository;

import com.topcit.aims.aims.infrastructure.persistence.entity.LeaveRequestOffClassJpaEntity;
import com.topcit.aims.aims.infrastructure.persistence.entity.OffClassRQStatusEnum;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequestOffClassJpaEntity, Long>{
    List<LeaveRequestOffClassJpaEntity> findByStatus(OffClassRQStatusEnum status);
    boolean existsByTeacher_UsernameAndClassEntity_IdAndStatusAndRequestType(String username, Long classId, OffClassRQStatusEnum status, String requestType);
}
