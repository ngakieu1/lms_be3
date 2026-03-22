package com.topcit.aims.aims.domain.repository;

import com.topcit.aims.aims.infrastructure.persistence.entity.ClassJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClassRepository extends JpaRepository<ClassJpaEntity, Long> {
    List<ClassJpaEntity> findByStudents_Username(String username);
    List<ClassJpaEntity> findByMainEnglishTeacher_UsernameOrHomeroomTeacher_Username(String englishTeacherUsername, String homeroomTeacherUsername);
}
