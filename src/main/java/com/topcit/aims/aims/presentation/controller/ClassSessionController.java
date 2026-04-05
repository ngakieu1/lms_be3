package com.topcit.aims.aims.presentation.controller;

import com.topcit.aims.aims.domain.repository.ClassSessionRepository;
import com.topcit.aims.aims.infrastructure.persistence.entity.ClassSessionJpaEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/sessions")
@RequiredArgsConstructor
public class ClassSessionController {
    private final ClassSessionRepository classSessionRepository;
    @PreAuthorize("hasAnyAuthority('ADMIN', 'ROLE_ADMIN', 'ROLE_TEACHER_ENGLISH', 'ROLE_TEACHER_HOMEROOM')")
    @PutMapping("/{sessionId}/log")
    public ResponseEntity<?> updateSessionLog(
            @PathVariable Long sessionId,
            @RequestBody Map<String, String> payload) {

        ClassSessionJpaEntity session = classSessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy buổi học!"));

        // Cập nhật các trường nội dung
        if (payload.containsKey("content")) session.setUnitContent(payload.get("content"));
        if (payload.containsKey("teacherComment")) session.setAssessmentReport(payload.get("teacherComment"));
        if (payload.containsKey("homework")) session.setHomeworkNote(payload.get("homework"));
        if (payload.containsKey("hrConfirmation")) session.setConfirmedByHomeroom(Boolean.parseBoolean(payload.get("hrConfirmation")));
        if (payload.containsKey("hrConfirmed")){
            // Ép kiểu sang boolean và lưu vào DB
            boolean isConfirmed = Boolean.parseBoolean(payload.get("hrConfirmed"));
            session.setConfirmedByHomeroom(isConfirmed);
        }

        classSessionRepository.save(session);
        return ResponseEntity.ok(Map.of("message", "Cập nhật nhật ký giảng dạy thành công!"));
    }
}
