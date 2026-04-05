package com.topcit.aims.aims.presentation.controller;

import com.topcit.aims.aims.domain.repository.ClassSessionRepository;
import com.topcit.aims.aims.domain.repository.LeaveRequestRepository;
import com.topcit.aims.aims.infrastructure.persistence.entity.ClassSessionJpaEntity;
import com.topcit.aims.aims.infrastructure.persistence.entity.LeaveRequestOffClassJpaEntity;
import com.topcit.aims.aims.infrastructure.persistence.entity.OffClassRQStatusEnum;
import com.topcit.aims.aims.infrastructure.persistence.entity.SessionStatusEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/leave-requests")
@RequiredArgsConstructor
public class AdminLeaveRequestController {
    private final ClassSessionRepository classSessionRepository;
    private final LeaveRequestRepository leaveRequestRepository;
    @PreAuthorize("hasAnyAuthority('ADMIN', 'ROLE_ADMIN')")
    @GetMapping("/pending")
    public ResponseEntity<?> getPendingRequests() {
        List<LeaveRequestOffClassJpaEntity> pendingRequests = leaveRequestRepository.findByStatus(OffClassRQStatusEnum.PENDING);
        List<Map<String, Object>> responseList = new ArrayList<>();

        for (LeaveRequestOffClassJpaEntity req : pendingRequests) {
            Map<String, Object> map = new HashMap<>();

            map.put("id", req.getId());
            map.put("requestType", req.getRequestType());
            map.put("reason", req.getReason());
            map.put("proofUrl", req.getProofUrl());

            // 🌟 1. LẤY NGÀY GỬI (Tránh lỗi null nếu DB cũ chưa có ngày)
            if (req.getCreatedAt() != null) {
                map.put("createdAt", req.getCreatedAt().toString());
            }

            // 🌟 2. LẤY THÔNG TIN CA HỌC (Nếu là xin nghỉ buổi)
            if (req.getSession() != null) {
                map.put("sessionDate", req.getSession().getSessionDate().toString());
                if (req.getSession().getStartTime() != null) {
                    map.put("startTime", req.getSession().getStartTime().toString());
                    map.put("endTime", req.getSession().getEndTime().toString());
                }
            }

            // 🌟 3. LẤY TÊN GIÁO VIÊN
            if (req.getTeacher() != null) {
                map.put("teacher", Map.of("username", req.getTeacher().getUsername()));
            }

            // 🌟 4. LẤY TÊN LỚP HỌC
            if (req.getClassEntity() != null) {
                map.put("classEntity", Map.of("className", req.getClassEntity().getClassName()));
            }

            responseList.add(map);
        }

        return ResponseEntity.ok(responseList);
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
