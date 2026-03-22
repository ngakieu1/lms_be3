package com.topcit.aims.aims.presentation.controller;

import com.topcit.aims.aims.domain.repository.ClassSessionRepository;
import com.topcit.aims.aims.domain.repository.UserRepository;
import com.topcit.aims.aims.infrastructure.persistence.entity.ClassSessionJpaEntity;
import com.topcit.aims.aims.infrastructure.persistence.entity.UserJpaEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/student/schedule")
@RequiredArgsConstructor
public class StudentScheduleController {
    private final ClassSessionRepository classSessionRepository;
    private final UserRepository userRepository;
    @PreAuthorize("hasAuthority('ROLE_STUDENT')")
    @GetMapping("/my-sessions")
    public ResponseEntity<?> getMySchedule(Authentication authentication){
        UserJpaEntity student = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy học sinh"));
        List<ClassSessionJpaEntity> mySessions = classSessionRepository.findByStudentIdOrderBySessionDateAsc(student.getId());
        return ResponseEntity.ok(mySessions);
    }
}
