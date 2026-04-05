package com.topcit.aims.aims.presentation.controller;

import com.topcit.aims.aims.domain.repository.ClassRepository;
import com.topcit.aims.aims.domain.repository.ClassSessionRepository;
import com.topcit.aims.aims.domain.repository.UserRepository;
import com.topcit.aims.aims.infrastructure.persistence.entity.ClassJpaEntity;
import com.topcit.aims.aims.infrastructure.persistence.entity.ClassSessionJpaEntity;
import com.topcit.aims.aims.infrastructure.persistence.entity.MaterialJpaEntity;
import com.topcit.aims.aims.infrastructure.persistence.entity.UserJpaEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/shared/class-dashboard")
@RequiredArgsConstructor
public class SharedClassDashboardController {
    private final ClassRepository classRepository;
    private final ClassSessionRepository classSessionRepository;
    private final UserRepository userRepository;
    @GetMapping("/{classId}")
    public ResponseEntity<?> getClassDashboard(@PathVariable Long classId, Authentication authentication){
        UserJpaEntity currentUser = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng!"));
        boolean isStudent = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role -> role.equals("STUDENT") || role.equals("ROLE_STUDENT"));
        ClassJpaEntity classInfo = classRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy lớp học!"));
        List<ClassSessionJpaEntity> sessions = classSessionRepository.findByClassEntityIdOrderBySessionDateAscStartTimeAsc(classId);
        Map<String, Object> response = new HashMap<>();
        Map<String, Object> headerInfo = new HashMap<>();
        headerInfo.put("id", classInfo.getId());
        headerInfo.put("className", classInfo.getClassName());
        headerInfo.put("levelName", classInfo.getLevel() != null ? classInfo.getLevel().getNameLevel() : "");
        headerInfo.put("homeroomTeacher", classInfo.getHomeroomTeacher() != null ? classInfo.getHomeroomTeacher().getUsername() : "Chưa phân công");
        headerInfo.put("englishTeacher", classInfo.getMainEnglishTeacher() != null ? classInfo.getMainEnglishTeacher().getUsername() : "Chưa phân công");
        // headerInfo.put("classMeetLink", classInfo.getMeetLink());
        response.put("header", headerInfo);
        List<Map<String, Object>> studentsList = new ArrayList<>();
        for (UserJpaEntity student : classInfo.getStudents()){
            if (isStudent && !student.getId().equals(currentUser.getId())){
                continue;
            }
            Map<String, Object> stuMap = new HashMap<>();
            stuMap.put("id", student.getId());
            stuMap.put("username", student.getUsername());
            stuMap.put("fullName", student.getFullName());
            stuMap.put("email", student.getEmail());
            // Có thể thêm cột Tuition Fee, Parent Name sau nếu DB có
            studentsList.add(stuMap);
        }
        response.put("students", studentsList);

        List<Map<String, Object>> materialsList = new ArrayList<>();
        for (MaterialJpaEntity material : classInfo.getMaterials()) {
            Map<String, Object> matMap = new HashMap<>();
            matMap.put("id", material.getId());
            matMap.put("title", material.getTitle()); // VD: "Slide Starters 2"
            matMap.put("description", material.getDescription());
            matMap.put("fileUrl", material.getFileUrl()); // Link Cloudinary để tải hoặc xem
            matMap.put("fileType", material.getFileType());
            materialsList.add(matMap);
        }
        response.put("materials", materialsList);

        List<Map<String, Object>> sessionsLog = new ArrayList<>();
        for (ClassSessionJpaEntity session : sessions){
            Map<String, Object> sesMap = new HashMap<>();
            sesMap.put("id", session.getId());
            sesMap.put("lessonNo", session.getLessonNo());
            sesMap.put("date", session.getSessionDate());
            sesMap.put("time", session.getStartTime() + " - " + session.getEndTime());
            sesMap.put("teacherName", session.getTeacher() != null ? session.getTeacher().getUsername() : "Đang trống");
            sesMap.put("status", session.getStatuss());
            sesMap.put("unitContent", session.getUnitContent());
            sesMap.put("assessmentReport", session.getAssessmentReport());
            sesMap.put("recordingLink", session.getRecordingLink());
            sesMap.put("homeworkNote", session.getHomeworkNote());
            if (!isStudent){
                sesMap.put("hrConfirmed", session.getConfirmedByHomeroom());
            }
            if (session.getTeacher() != null){
                Map<String, Object> teacherMap = new HashMap<>();
                teacherMap.put("id", session.getTeacher().getId());
                teacherMap.put("username", session.getTeacher().getUsername());
                sesMap.put("teacher", teacherMap);
            }
            sessionsLog.add(sesMap);
        }
        response.put("sessions", sessionsLog);
        return ResponseEntity.ok(response);
    }
}
