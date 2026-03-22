package com.topcit.aims.aims.presentation.controller;

import com.topcit.aims.aims.domain.repository.ClassSessionRepository;
import com.topcit.aims.aims.domain.repository.UserRepository;
import com.topcit.aims.aims.infrastructure.persistence.entity.ClassSessionJpaEntity;
import com.topcit.aims.aims.infrastructure.persistence.entity.SessionStatusEnum;
import com.topcit.aims.aims.infrastructure.persistence.entity.UserJpaEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teacher/schedule")
@RequiredArgsConstructor
public class TeacherScheduleController {
    private final ClassSessionRepository classSessionRepository;
    private final UserRepository userRepository;
    @PreAuthorize("hasAuthority('ROLE_TEACHER_ENGLISH') or hasAuthority('ROLE_TEACHER_HOMEROOM')")
    @GetMapping("/my-sessions")
    public ResponseEntity<?> getMySchedule(Authentication authentication){
        UserJpaEntity teacher = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy giáo viên"));
        //System.out.println("=====> GIÁO VIÊN ĐANG ĐĂNG NHẬP CÓ ID LÀ: " + teacher.getId());
        List<ClassSessionJpaEntity> mySessions = classSessionRepository.findByTeacherIdOrderBySessionDateAsc(teacher.getId());
        //System.out.println("=====> SỐ BUỔI HỌC TÌM THẤY TRONG DB: " + mySessions.size());
        return ResponseEntity.ok(mySessions);
    }
    @PostMapping("/leave-request/{sessionId}")
    @PreAuthorize("hasAnyAuthority('ROLE_TEACHER_ENGLISH', 'TEACHER_ENGLISH')")
    public ResponseEntity<?> requestLeave(@PathVariable Long sessionId, Authentication authentication){
        ClassSessionJpaEntity session = classSessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy buổi học!"));
        session.setStatuss(SessionStatusEnum.LEAVE_REQUESTED);
        classSessionRepository.save(session);
        return ResponseEntity.ok("Yêu cầu nghỉ dạy đã được gửi đi! Vui lòng chờ Admin duyệt.");
    }
}

