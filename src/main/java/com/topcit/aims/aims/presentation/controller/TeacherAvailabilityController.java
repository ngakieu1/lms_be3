package com.topcit.aims.aims.presentation.controller;

import com.topcit.aims.aims.domain.repository.TeacherAvailabilityRepository;
import com.topcit.aims.aims.domain.repository.UserRepository;
import com.topcit.aims.aims.infrastructure.persistence.entity.TeacherAvailabilityJpaEntity;
import com.topcit.aims.aims.infrastructure.persistence.entity.UserJpaEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.net.Authenticator;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/teacher/availability")
@RequiredArgsConstructor
public class TeacherAvailabilityController {
    private final TeacherAvailabilityRepository teacherAvailabilityRepository;
    private final UserRepository userRepository;
    //1. Lay lich ranh co dinh
    @GetMapping
    public ResponseEntity<?> getAvailability(Authentication authentication){
        UserJpaEntity teacher = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy giáo viên"));
        List<TeacherAvailabilityJpaEntity> slots = teacherAvailabilityRepository.findByTeacherId(teacher.getId());
        return ResponseEntity.ok(slots);
    }
    //Dang ky bo sung lich ranh
    @PostMapping("/add")
    public ResponseEntity<?> addSlot(Authentication auth, @RequestBody Map<String, String> payload){
        UserJpaEntity teacher = userRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy giáo viên"));
        DayOfWeek dayOfWeek = DayOfWeek.valueOf(payload.get("dayOfWeek").toUpperCase());
        LocalTime startTime = LocalTime.parse(payload.get("startTime"));
        LocalTime endTime = LocalTime.parse(payload.get("endTime"));
        if (teacherAvailabilityRepository.existsOverlapSlot(teacher.getId(), dayOfWeek, startTime, endTime)) {
            return ResponseEntity.badRequest().body("Lịch rảnh bị trùng với lịch đã tồn tại");
        }
        TeacherAvailabilityJpaEntity slot = new TeacherAvailabilityJpaEntity();
        slot.setTeacher(teacher);
        slot.setDayOfWeek(dayOfWeek);
        slot.setStartTime(startTime);
        slot.setEndTime(endTime);
        slot.setStatus(com.topcit.aims.aims.infrastructure.persistence.entity.AvailabilityStatus.ACTIVE);
        teacherAvailabilityRepository.save(slot);
        return ResponseEntity.ok(Map.of("message", "Đăng ký slot thành công!"));
    }
    //Huy slot lich ranh
    @PostMapping("/cancel/{slotId}")
    public ResponseEntity<?> cancelSlot(Authentication auth, @PathVariable Long slotId, @RequestBody Map<String, String> payload) {
        TeacherAvailabilityJpaEntity slot = teacherAvailabilityRepository.findById(slotId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy slot"));
        // TODO: Viết logic kiểm tra xem Slot này đã được gán vào ClassSession nào chưa.
        // Ví dụ: boolean hasSession = classSessionRepository.existsByAvailabilityId(slotId);
        boolean hasSession = checkSessionMockLogic(slotId); // Đang dùng hàm giả lập
        if (!hasSession) {
            slot.setStatus(com.topcit.aims.aims.infrastructure.persistence.entity.AvailabilityStatus.INACTIVE);
            teacherAvailabilityRepository.save(slot);
            return ResponseEntity.ok(Map.of("message", "Hủy slot thành công! (Slot trống)"));
        } else {
            String reason = payload.get("reason");
            if (reason == null || reason.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("message", "Bắt buộc phải nhập lý do huỷ vì slot này đã có lớp học!"));
            }
            slot.setStatus(com.topcit.aims.aims.infrastructure.persistence.entity.AvailabilityStatus.PENDING_CANCEL);
            slot.setCancelReason(reason);
            teacherAvailabilityRepository.save(slot);
            return ResponseEntity.ok(Map.of("message", "Đã gửi yêu cầu huỷ lịch cho Admin phê duyệt."));
        }
    }

        // Hàm giả lập (Bạn tự thay bằng logic check Database thực tế của bảng Class/Session nhé)
        private boolean checkSessionMockLogic (Long slotId){
            return slotId % 2 == 0; // Tạm thời giả lập: ID chẵn là có lớp, ID lẻ là trống
        }
}
