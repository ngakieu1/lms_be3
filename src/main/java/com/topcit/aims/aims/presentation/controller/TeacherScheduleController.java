package com.topcit.aims.aims.presentation.controller;

import com.topcit.aims.aims.domain.repository.ClassSessionRepository;
import com.topcit.aims.aims.domain.repository.LeaveRequestRepository;
import com.topcit.aims.aims.domain.repository.UserRepository;
import com.topcit.aims.aims.infrastructure.persistence.entity.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/teacher/schedule")
@RequiredArgsConstructor
public class TeacherScheduleController {
    private final ClassSessionRepository classSessionRepository;
    private final UserRepository userRepository;
    private final LeaveRequestRepository leaveRequestRepository;
    @PreAuthorize("hasAuthority('ROLE_TEACHER_ENGLISH') or hasAuthority('ROLE_TEACHER_HOMEROOM')")
    @GetMapping("/my-sessions")
    public ResponseEntity<?> getMySchedule(Authentication authentication){
        UserJpaEntity teacher = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy giáo viên"));
        //System.out.println("=====> GIÁO VIÊN ĐANG ĐĂNG NHẬP CÓ ID LÀ: " + teacher.getId());
        List<ClassSessionJpaEntity> mySessions = classSessionRepository.findByTeacherIdOrderBySessionDateAsc(teacher.getId());
        List<Map<String, Object>> responseList = new ArrayList<>();

        for (ClassSessionJpaEntity session : mySessions) {
            Map<String, Object> map = new HashMap<>();

            map.put("id", session.getId());

            if (session.getSessionDate() != null) map.put("sessionDate", session.getSessionDate().toString());
            if (session.getStartTime() != null) map.put("startTime", session.getStartTime().toString());
            if (session.getEndTime() != null) map.put("endTime", session.getEndTime().toString());
            if (session.getStatuss() != null) map.put("statuss", session.getStatuss().name());

            // QUAN TRỌNG NHẤT: Đóng gói thông tin Lớp học để Frontend không bị N/A
            if (session.getClassEntity() != null) {
                map.put("classEntity", Map.of(
                        "id", session.getClassEntity().getId(),
                        "className", session.getClassEntity().getClassName()
                ));
            }

            responseList.add(map);
        }

        return ResponseEntity.ok(responseList);
    }
        //System.out.println("=====> SỐ BUỔI HỌC TÌM THẤY TRONG DB: " + mySessions.size());
//        return ResponseEntity.ok(mySessions);
//    }
//    public ResponseEntity<?> getMySchedule(Authentication authentication){
//        UserJpaEntity teacher = userRepository.findByUsername(authentication.getName())
//                .orElseThrow(() -> new RuntimeException("Không tìm thấy giáo viên"));
//
//        // Lấy toàn bộ buổi học từ DB lên
//        List<ClassSessionJpaEntity> mySessions = classSessionRepository.findByTeacherIdOrderBySessionDateAsc(teacher.getId());
//
//        // 🌟 TẠO DANH SÁCH MỚI ĐỂ LỌC DỮ LIỆU
//        List<ClassSessionJpaEntity> filteredSessions = new ArrayList<>();
//
//        for (ClassSessionJpaEntity session : mySessions) {
//            // 🌟 BỎ QUA các ca học đang chờ Admin xếp người thay thế (PENDING)
//            // Lưu ý: Đổi SessionStatusEnum.PENDING thành Enum đúng của bạn nếu bạn dùng tên khác
//            if (session.getStatuss() != SessionStatusEnum.LEAVE_REQUESTED) {
//                filteredSessions.add(session);
//            }
//        }
//
//        // Trả về danh sách đã được lọc sạch sẽ
//        return ResponseEntity.ok(filteredSessions);
//    }

    @PostMapping("/leave-request/{sessionId}")
    @PreAuthorize("hasAnyAuthority('ROLE_TEACHER_ENGLISH', 'TEACHER_ENGLISH')")
    public ResponseEntity<?> requestLeave(@PathVariable Long sessionId, Authentication authentication){
        ClassSessionJpaEntity session = classSessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy buổi học!"));
        UserJpaEntity teacher = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy giáo viên"));
        session.setStatuss(SessionStatusEnum.LEAVE_REQUESTED);
        classSessionRepository.save(session);
        LeaveRequestOffClassJpaEntity request = new LeaveRequestOffClassJpaEntity();
        request.setTeacher(teacher);
        request.setClassEntity(session.getClassEntity());
        request.setSession(session); // Nhét Session vào đơn
        request.setRequestType("LEAVE_SESSION"); // Phân loại: Xin nghỉ buổi
        // Tạm thời tự sinh lý do (Vì màn hình cũ chưa có form điền lý do)
        request.setReason("Xin nghỉ buổi học ngày " + session.getSessionDate());
        request.setStatus(OffClassRQStatusEnum.PENDING);

        leaveRequestRepository.save(request);
        return ResponseEntity.ok("Yêu cầu nghỉ dạy đã được gửi đi! Vui lòng chờ Admin duyệt.");
    }
}

