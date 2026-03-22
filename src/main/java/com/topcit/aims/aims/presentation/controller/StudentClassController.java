package com.topcit.aims.aims.presentation.controller;

import com.topcit.aims.aims.domain.repository.ClassRepository;
import com.topcit.aims.aims.infrastructure.persistence.entity.ClassJpaEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/student/classes")
@RequiredArgsConstructor
public class StudentClassController {
    private final ClassRepository classRepository;
    @PreAuthorize("hasAnyAuthority('STUDENT', 'ROLE_STUDENT')")
    @GetMapping
    public ResponseEntity<?> getMyClasses(Authentication authentication) {
        String currentUsername = authentication.getName();
        List<ClassJpaEntity> myClasses = classRepository.findByStudents_Username(currentUsername);
        return ResponseEntity.ok(myClasses);
    }
}
