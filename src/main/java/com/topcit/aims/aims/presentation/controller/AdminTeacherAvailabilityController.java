package com.topcit.aims.aims.presentation.controller;

import com.topcit.aims.aims.domain.repository.TeacherAvailabilityRepository;
import com.topcit.aims.aims.infrastructure.persistence.entity.TeacherAvailabilityJpaEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/teacher-availability")
@RequiredArgsConstructor
public class AdminTeacherAvailabilityController {
    private final TeacherAvailabilityRepository teacherAvailabilityRepository;
    @PreAuthorize("hasAnyAuthority('ADMIN', 'ROLE_ADMIN')")
    @GetMapping("/{teacherId}")
    public ResponseEntity<?> getTeacherAvailability(@PathVariable Long teacherId){
        return ResponseEntity.ok(teacherAvailabilityRepository.findByTeacherId(teacherId));
    }

    //Xem danh sach cac yeu cau xin huy lich
    @PreAuthorize("hasAnyAuthority('ADMIN','ROLE_ADMIN')")
    @GetMapping("/pending-requests")
    public ResponseEntity<?> getPendingRequests(){
        return ResponseEntity.ok(teacherAvailabilityRepository.findByStatus(com.topcit.aims.aims.infrastructure.persistence.entity.AvailabilityStatus.PENDING_CANCEL));
    }
    //Phe duyet yeu cau huy
    @PreAuthorize("hasAnyAuthority('ADMIN', 'ROLE_ADMIN')")
    @PostMapping("/approve-cancel/{slotId}")
    public ResponseEntity<?> approveCancel(@PathVariable Long slotId){
        TeacherAvailabilityJpaEntity slot = teacherAvailabilityRepository.findById(slotId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy slot"));
        if (slot.getStatus() != com.topcit.aims.aims.infrastructure.persistence.entity.AvailabilityStatus.PENDING_CANCEL) {
            return ResponseEntity.badRequest().body("Slot không ở trạng thái chờ hủy");
        }
        slot.setStatus(com.topcit.aims.aims.infrastructure.persistence.entity.AvailabilityStatus.INACTIVE);
        teacherAvailabilityRepository.save(slot);
        return ResponseEntity.ok(Map.of("message", "Đã phê duyệt yêu cầu huỷ lịch."));
    }
    //Tu choi yeu cau huy
    @PreAuthorize("hasAnyAuthority('ADMIN', 'ROLE_ADMIN')")
    @PostMapping("/reject-cancel/{slotId}")
    public ResponseEntity<?> rejectCancel(@PathVariable Long slotId){
        TeacherAvailabilityJpaEntity slot = teacherAvailabilityRepository.findById(slotId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy slot"));
        if (slot.getStatus() != com.topcit.aims.aims.infrastructure.persistence.entity.AvailabilityStatus.PENDING_CANCEL) {
            return ResponseEntity.badRequest().body("Slot không ở trạng thái chờ hủy");
        }
        slot.setStatus(com.topcit.aims.aims.infrastructure.persistence.entity.AvailabilityStatus.ACTIVE);
        slot.setCancelReason(null);
        teacherAvailabilityRepository.save(slot);
        return ResponseEntity.ok(Map.of("message", "Đã từ chối yêu cầu huỷ lịch. Slot vẫn giữ nguyên."));
    }
}
