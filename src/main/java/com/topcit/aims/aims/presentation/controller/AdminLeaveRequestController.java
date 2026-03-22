package com.topcit.aims.aims.presentation.controller;

import com.topcit.aims.aims.domain.repository.ClassRepository;
import com.topcit.aims.aims.domain.repository.ClassSessionRepository;
import com.topcit.aims.aims.domain.repository.LeaveRequestRepository;
import com.topcit.aims.aims.infrastructure.persistence.entity.*;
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
    private final ClassRepository classRepository;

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
            map.put("createdAt", req.getCreatedAt().toString());

            if (req.getSession() != null) {
                map.put("sessionDate", req.getSession().getSessionDate().toString());
                map.put("startTime", req.getSession().getStartTime().toString());
                map.put("endTime", req.getSession().getEndTime().toString());
            }
            // Đóng gói thông tin Giáo viên
            if (req.getTeacher() != null) {
                map.put("teacher", Map.of("username", req.getTeacher().getUsername()));
            }

            // Đóng gói thông tin Lớp học
            if (req.getClassEntity() != null) {
                map.put("classEntity", Map.of("className", req.getClassEntity().getClassName()));
            }

            responseList.add(map);
        }

        return ResponseEntity.ok(responseList);
    }

    //  2. PHÊ DUYỆT ĐƠN (APPROVE)
    @PreAuthorize("hasAuthority('ADMIN') or hasAuthority('ROLE_ADMIN')")
    @PostMapping("/{id}/approve")
    public ResponseEntity<?> approveRequest(@PathVariable Long id) {
        LeaveRequestOffClassJpaEntity req = leaveRequestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy yêu cầu xin nghỉ!"));

        req.setStatus(OffClassRQStatusEnum.APPROVED);
        leaveRequestRepository.save(req);

        // Ghi chú: Trong thực tế, tại đây bạn có thể code thêm logic:
        // Nếu là xin rút khỏi lớp (LEAVE_CLASS), tự động gỡ tên GV đó khỏi bảng Lớp học.
        // Tuy nhiên, việc để Admin tự tay xếp lại giáo viên ở màn hình Chi tiết lớp thường an toàn hơn.
        if ("LEAVE_CLASS".equals(req.getRequestType()) && req.getClassEntity() != null) {
            ClassJpaEntity cls = req.getClassEntity();
            Long teacherId = req.getTeacher().getId();

            // Kiểm tra xem GV này là GV Tiếng Anh hay GV Chủ nhiệm để set về null
            if (cls.getMainEnglishTeacher() != null && cls.getMainEnglishTeacher().getId().equals(teacherId)) {
                cls.setMainEnglishTeacher(null);
            }
            if (cls.getHomeroomTeacher() != null && cls.getHomeroomTeacher().getId().equals(teacherId)) {
                cls.setHomeroomTeacher(null);
            }
            // Lưu lại lớp học đã bị trống giáo viên
            classRepository.save(cls);
        }

        if ("LEAVE_SESSION".equals(req.getRequestType()) && req.getSession() != null) {
            ClassSessionJpaEntity session = req.getSession();
            // LƯU Ý: Chỗ này hãy điền Enum trạng thái CANCELLED/ABSENT tương ứng của bạn
            session.setStatuss(SessionStatusEnum.CANCEL);
            // session.setTeacher(null); // Bỏ giáo viên khỏi buổi học đó
            classSessionRepository.save(session);
        }

        return ResponseEntity.ok(Map.of("message", "Đã phê duyệt đơn xin nghỉ thành công!"));
    }

    //  3. TỪ CHỐI ĐƠN (REJECT)
    @PreAuthorize("hasAuthority('ADMIN') or hasAuthority('ROLE_ADMIN')")
    @PostMapping("/{id}/reject")
    public ResponseEntity<?> rejectRequest(@PathVariable Long id) {
        LeaveRequestOffClassJpaEntity req = leaveRequestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy yêu cầu xin nghỉ!"));

        req.setStatus(OffClassRQStatusEnum.REJECTED);
        leaveRequestRepository.save(req);

        if ("LEAVE_SESSION".equals(req.getRequestType()) && req.getSession() != null) {
            ClassSessionJpaEntity session = req.getSession();
            // Đổi SessionStatusEnum.PENDING thành Enum tương ứng với trạng thái bình thường của bạn
            session.setStatuss(SessionStatusEnum.CANCEL);
            classSessionRepository.save(session);
        }
        return ResponseEntity.ok(Map.of("message", "Đã từ chối đơn xin nghỉ!"));
    }
}