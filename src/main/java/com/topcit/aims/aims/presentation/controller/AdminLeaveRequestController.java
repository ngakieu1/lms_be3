package com.topcit.aims.aims.presentation.controller;

import com.topcit.aims.aims.domain.repository.ClassSessionRepository;
import com.topcit.aims.aims.infrastructure.persistence.entity.ClassSessionJpaEntity;
import com.topcit.aims.aims.infrastructure.persistence.entity.SessionStatusEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/leave-requests")
@RequiredArgsConstructor
public class AdminLeaveRequestController {
    private final ClassSessionRepository classSessionRepository;
    @PreAuthorize("hasAnyAuthority('ADMIN', 'ROLE_ADMIN')")
    @GetMapping("/pending")
    public ResponseEntity<?> getPendingLeaveRequests(){
        List<ClassSessionJpaEntity> pendingSessions = classSessionRepository.findByStatuss(SessionStatusEnum.LEAVE_REQUESTED);
        return ResponseEntity.ok(pendingSessions);
    }
    @PreAuthorize("hasAnyAuthority('ADMIN', 'ROLE_ADMIN')")
    @PostMapping("/approve/{sessionId}")
    public ResponseEntity<?> approveLeave(@PathVariable Long sessionId){
        ClassSessionJpaEntity session = classSessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy buổi học"));
        session.setStatuss(SessionStatusEnum.PENDING);
        session.setTeacher(null);

        classSessionRepository.save(session);
        return ResponseEntity.ok(Map.of("message", "Đã duyệt xin nghỉ. Buổi học đang trống giáo viên."));
    }
    @PreAuthorize("hasAnyAuthority('ADMIN', 'ROLE_ADMIN')")
    @PostMapping("/reject/{sessionId}")
    public ResponseEntity<?> rejectLeave(@PathVariable Long sessionId) {
        ClassSessionJpaEntity session = classSessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy buổi học"));

        // Từ chối thì ép quay lại trạng thái PENDING nhưng vẫn GIỮ NGUYÊN giáo viên cũ (Bắt đi dạy)
        session.setStatuss(SessionStatusEnum.PENDING);

        classSessionRepository.save(session);
        return ResponseEntity.ok(Map.of("message", "Đã từ chối. Giáo viên bắt buộc phải dạy buổi này."));
    }
}
