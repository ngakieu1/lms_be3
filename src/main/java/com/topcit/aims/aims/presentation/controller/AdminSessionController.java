package com.topcit.aims.aims.presentation.controller;

import com.topcit.aims.aims.domain.repository.ClassSessionRepository;
import com.topcit.aims.aims.domain.repository.UserRepository;
import com.topcit.aims.aims.infrastructure.persistence.entity.ClassSessionJpaEntity;
import com.topcit.aims.aims.infrastructure.persistence.entity.UserJpaEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/sessions")
@RequiredArgsConstructor
public class AdminSessionController {
    private final ClassSessionRepository classSessionRepository;
    private final UserRepository userRepository;

    @PreAuthorize("hasAnyAuthority('ADMIN', 'ROLE_ADMIN')")
    @GetMapping("/orphaned")
    public ResponseEntity<?> getOrphanedSessions() {
        List<ClassSessionJpaEntity> orphanedSessions = classSessionRepository.findByTeacherIsNullOrderBySessionDateAsc();
        return ResponseEntity.ok(orphanedSessions);
    }
    @PreAuthorize("hasAnyAuthority('ADMIN', 'ROLE_ADMIN')")
    @PostMapping("/{sessionId}/assign-teacher")
    public ResponseEntity<?> assignTeacher(@PathVariable Long sessionId, @RequestBody Map<String, Long> payload) {
        Long teacherId = payload.get("teacherId");
        if (teacherId == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Vui lòng chọn giáo viên!"));
        }

        ClassSessionJpaEntity session = classSessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy buổi học"));

        UserJpaEntity newTeacher = userRepository.findById(teacherId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy giáo viên"));

        // Gán giáo viên mới vào buổi học
        session.setTeacher(newTeacher);

        // Cập nhật lại Database
        classSessionRepository.save(session);

        return ResponseEntity.ok(Map.of("message", "Đã gán giáo viên dạy thay thành công!"));
    }
}
