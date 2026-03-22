package com.topcit.aims.aims.domain.repository;

import com.topcit.aims.aims.infrastructure.persistence.entity.ClassStatusJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClassStatusRepository extends JpaRepository<ClassStatusJpaEntity, Long> {
}
