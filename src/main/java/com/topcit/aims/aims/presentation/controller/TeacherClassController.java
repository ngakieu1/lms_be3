//package com.topcit.aims.aims.presentation.controller;
//
//import com.topcit.aims.aims.domain.repository.ClassRepository;
//import com.topcit.aims.aims.domain.repository.ClassSessionRepository;
//import com.topcit.aims.aims.domain.repository.LeaveRequestRepository;
//import com.topcit.aims.aims.domain.repository.UserRepository;
//import com.topcit.aims.aims.infrastructure.persistence.entity.*;
//import lombok.RequiredArgsConstructor;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.access.prepost.PreAuthorize;
//import org.springframework.security.core.Authentication;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.ArrayList;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//
//@RestController
//@RequestMapping("/api/teacher/classes")
//@RequiredArgsConstructor
//public class TeacherClassController {
//    private final ClassRepository classRepository;
//    private final ClassSessionRepository classSessionRepository;
//    private final UserRepository userRepository;
//    private final LeaveRequestRepository leaveRequestRepository;
//
//    @PreAuthorize("hasAuthority('ROLE_TEACHER_ENGLISH') or hasAuthority('ROLE_TEACHER_HOMEROOM')")
//    @GetMapping
//    public ResponseEntity<?> getMyClasses(Authentication authentication) {
//        String username = authentication.getName();
//
//        List<ClassJpaEntity> myClasses = classRepository.findByMainEnglishTeacher_UsernameOrHomeroomTeacher_Username(username, username);
//        List<Map<String, Object>> responseList = new ArrayList<>();
//
//        for (ClassJpaEntity cls : myClasses) {
//            Map<String, Object> classMap = new HashMap<>();
//
//            // Các thông tin cơ bản
//            classMap.put("id", cls.getId());
//            classMap.put("className", cls.getClassName());
//            classMap.put("maxStudent", cls.getMaxStudent());
//
//            // Level và Trạng thái
//            if (cls.getLevel() != null) {
//                classMap.put("level", Map.of("levelName", cls.getLevel().getNameLevel()));
//            }
//            if (cls.getStatusClass() != null) {
//                classMap.put("statusClass", Map.of("statusName", cls.getStatusClass().getNameClassStatus()));
//            }
//
//            // Giáo viên
//            if (cls.getMainEnglishTeacher() != null) {
//                classMap.put("mainEnglishTeacher", Map.of("username", cls.getMainEnglishTeacher().getUsername()));
//            }
//            if (cls.getHomeroomTeacher() != null) {
//                classMap.put("homeroomTeacher", Map.of("username", cls.getHomeroomTeacher().getUsername()));
//            }
//
//            // Đếm sĩ số học sinh
//            List<Map<String, Object>> students = new ArrayList<>();
//            if (cls.getStudents() != null) {
//                cls.getStudents().forEach(st -> students.add(Map.of("id", st.getId())));
//            }
//            classMap.put("students", students);
//
//            List<Map<String, Object>> sessionsList = new ArrayList<>();
//
//            List<ClassSessionJpaEntity> classSessions = classSessionRepository.findByClassEntity_IdOrderBySessionDateAsc(cls.getId());
//
//            for (ClassSessionJpaEntity ses : classSessions) {
//                sessionsList.add(Map.of("sessionDate", ses.getSessionDate().toString()));
//            }
//            classMap.put("sessions", sessionsList);
//
//            boolean isRequested = leaveRequestRepository.existsByTeacher_UsernameAndClassEntity_IdAndStatusAndRequestType(
//                    username, cls.getId(), OffClassRQStatusEnum.PENDING, "LEAVE_CLASS"
//            );
//            classMap.put("isLeaveRequested", isRequested);
//
//            responseList.add(classMap);
//        }
//        return ResponseEntity.ok(responseList);
//    }
//    @PreAuthorize("hasAnyAuthority('TEACHER_ENGLISH', 'ROLE_TEACHER_ENGLISH', 'TEACHER_HOMEROOM', 'ROLE_TEACHER_HOMEROOM')")
//    @PostMapping("/{classId}/leave-request")
//    public ResponseEntity<?> requestLeaveClass(@PathVariable Long classId, @RequestBody Map<String, String> payload, Authentication authentication){
//        String username = authentication.getName();
//        UserJpaEntity teacher = userRepository.findByUsername(username)
//                .orElseThrow(() -> new RuntimeException("Lỗi xác thực giáo viên"));
//        ClassJpaEntity classEntity = classRepository.findById(classId)
//                .orElseThrow(() -> new RuntimeException("Không tìm thấy lớp học!"));
//        String reason = payload.get("reason");
//        String proofUrl = payload.get("proofUrl");
//        if (reason == null || reason.trim().isEmpty()){
//            return ResponseEntity.badRequest().body(Map.of("message", "Vui lòng nhập lý do xin nghỉ!"));
//        }
//        LeaveRequestOffClassJpaEntity request = new LeaveRequestOffClassJpaEntity();
//        request.setTeacher(teacher);
//        request.setClassEntity(classEntity);
//        request.setRequestType("LEAVE_CLASS"); // Đánh dấu đây là đơn nghỉ nguyên lớp
//        request.setReason(reason);
//        request.setProofUrl(proofUrl);
//        request.setStatus(com.topcit.aims.aims.infrastructure.persistence.entity.OffClassRQStatusEnum.PENDING);
//        leaveRequestRepository.save(request);
//        return ResponseEntity.ok(Map.of("message", "Yêu cầu xin nghỉ lớp đã được gửi tới Admin!"));
//    }
//}
package com.topcit.aims.aims.presentation.controller;

import com.topcit.aims.aims.domain.repository.ClassRepository;
import com.topcit.aims.aims.domain.repository.ClassSessionRepository;
import com.topcit.aims.aims.domain.repository.LeaveRequestRepository;
import com.topcit.aims.aims.domain.repository.UserRepository;
import com.topcit.aims.aims.infrastructure.persistence.entity.ClassJpaEntity;
import com.topcit.aims.aims.infrastructure.persistence.entity.ClassSessionJpaEntity;
import com.topcit.aims.aims.infrastructure.persistence.entity.LeaveRequestOffClassJpaEntity;
import com.topcit.aims.aims.infrastructure.persistence.entity.UserJpaEntity;
// 🌟 IMPORT ENUM ĐỂ DÙNG CHUNG
import com.topcit.aims.aims.infrastructure.persistence.entity.OffClassRQStatusEnum;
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
@RequestMapping("/api/teacher/classes")
@RequiredArgsConstructor
public class TeacherClassController {
    private final ClassRepository classRepository;
    private final ClassSessionRepository classSessionRepository;
    private final UserRepository userRepository;
    private final LeaveRequestRepository leaveRequestRepository;

    @PreAuthorize("hasAuthority('ROLE_TEACHER_ENGLISH') or hasAuthority('ROLE_TEACHER_HOMEROOM')")
    @GetMapping
    public ResponseEntity<?> getMyClasses(Authentication authentication) {
        String username = authentication.getName();

        List<ClassJpaEntity> myClasses = classRepository.findByMainEnglishTeacher_UsernameOrHomeroomTeacher_Username(username, username);
        List<Map<String, Object>> responseList = new ArrayList<>();

        for (ClassJpaEntity cls : myClasses) {
            Map<String, Object> classMap = new HashMap<>();

            classMap.put("id", cls.getId());
            classMap.put("className", cls.getClassName());
            classMap.put("maxStudent", cls.getMaxStudent());

            if (cls.getLevel() != null) {
                classMap.put("level", Map.of("levelName", cls.getLevel().getNameLevel()));
            }
            if (cls.getStatusClass() != null) {
                classMap.put("statusClass", Map.of("statusName", cls.getStatusClass().getNameClassStatus()));
            }

            if (cls.getMainEnglishTeacher() != null) {
                classMap.put("mainEnglishTeacher", Map.of("username", cls.getMainEnglishTeacher().getUsername()));
            }
            if (cls.getHomeroomTeacher() != null) {
                classMap.put("homeroomTeacher", Map.of("username", cls.getHomeroomTeacher().getUsername()));
            }

            List<Map<String, Object>> students = new ArrayList<>();
            if (cls.getStudents() != null) {
                cls.getStudents().forEach(st -> students.add(Map.of("id", st.getId())));
            }
            classMap.put("students", students);

            List<Map<String, Object>> sessionsList = new ArrayList<>();
            List<ClassSessionJpaEntity> classSessions = classSessionRepository.findByClassEntity_IdOrderBySessionDateAsc(cls.getId());
            for (ClassSessionJpaEntity ses : classSessions) {
                sessionsList.add(Map.of("sessionDate", ses.getSessionDate().toString()));
            }
            classMap.put("sessions", sessionsList);

            // 🌟 ĐÃ SỬA LỖI 1: Dùng Enum OffClassRQStatusEnum thay vì String "PENDING"
            boolean isRequested = leaveRequestRepository.existsByTeacher_UsernameAndClassEntity_IdAndStatusAndRequestType(
                    username, cls.getId(), OffClassRQStatusEnum.PENDING, "LEAVE_CLASS"
            );
            classMap.put("isLeaveRequested", isRequested);

            responseList.add(classMap);
        }
        return ResponseEntity.ok(responseList);
    }

    // 🌟 ĐÃ SỬA LỖI 2: Thay đổi cú pháp phân quyền để chống lỗi 403
    @PreAuthorize("hasAuthority('ROLE_TEACHER_ENGLISH') or hasAuthority('ROLE_TEACHER_HOMEROOM')")
    @PostMapping("/{classId}/leave-request")
    public ResponseEntity<?> requestLeaveClass(@PathVariable Long classId, @RequestBody Map<String, String> payload, Authentication authentication){
        String username = authentication.getName();
        UserJpaEntity teacher = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Lỗi xác thực giáo viên"));
        ClassJpaEntity classEntity = classRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy lớp học!"));

        String reason = payload.get("reason");
        String proofUrl = payload.get("proofUrl");

        if (reason == null || reason.trim().isEmpty()){
            return ResponseEntity.badRequest().body(Map.of("message", "Vui lòng nhập lý do xin nghỉ!"));
        }

        LeaveRequestOffClassJpaEntity request = new LeaveRequestOffClassJpaEntity();
        request.setTeacher(teacher);
        request.setClassEntity(classEntity);
        request.setRequestType("LEAVE_CLASS");
        request.setReason(reason);
        request.setProofUrl(proofUrl);
        // Đã sử dụng Enum trực tiếp
        request.setStatus(OffClassRQStatusEnum.PENDING);

        leaveRequestRepository.save(request);

        return ResponseEntity.ok(Map.of("message", "Yêu cầu xin nghỉ lớp đã được gửi tới Admin!"));
    }
}