package com.topcit.aims.aims.presentation.controller;

import com.topcit.aims.aims.domain.repository.ClassSessionRepository;
import com.topcit.aims.aims.domain.repository.UserRepository;
import com.topcit.aims.aims.infrastructure.persistence.entity.ClassSessionJpaEntity;
import com.topcit.aims.aims.infrastructure.persistence.entity.SessionStatusEnum;
import com.topcit.aims.aims.infrastructure.persistence.entity.UserJpaEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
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
        // List<ClassSessionJpaEntity> orphanedSessions = classSessionRepository.findByTeacherIsNullOrderBySessionDateAsc();
        List<ClassSessionJpaEntity> orphanedSessions = classSessionRepository.findByStatussOrderBySessionDateAsc(SessionStatusEnum.CANCEL);

        List<Map<String, Object>> responseList = new ArrayList<>();
        for (ClassSessionJpaEntity session : orphanedSessions) {
            Map<String, Object> map = new HashMap<>();

            map.put("id", session.getId());
            map.put("sessionDate", session.getSessionDate().toString());
            map.put("startTime", session.getStartTime().toString());
            map.put("endTime", session.getEndTime().toString());

            if (session.getStatuss() != null) {
                map.put("statuss", session.getStatuss().name());
            }

            // Gói thêm Tên lớp học để Admin biết ca này thuộc lớp nào
            if (session.getClassEntity() != null) {
                map.put("classEntity", Map.of(
                        "id", session.getClassEntity().getId(),
                        "className", session.getClassEntity().getClassName()
                ));
            }

            // Gói thêm tên Giáo viên cũ (để Admin biết ai vừa xin nghỉ ca này)
            if (session.getTeacher() != null) {
                map.put("oldTeacher", session.getTeacher().getUsername());
            }

            responseList.add(map);
        }
        return ResponseEntity.ok(responseList);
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
