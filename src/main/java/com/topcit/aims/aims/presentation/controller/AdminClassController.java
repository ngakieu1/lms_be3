package com.topcit.aims.aims.presentation.controller;

import com.topcit.aims.aims.domain.repository.*;
import com.topcit.aims.aims.infrastructure.persistence.entity.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/admin/classes")
@RequiredArgsConstructor
public class AdminClassController {
    private final ClassRepository classRepository;
    private final ClassSessionRepository classSessionRepository;
    private final TeacherAvailabilityRepository teacherAvailabilityRepository;
    private final LevelRepository levelRepository;
    private final ClassStatusRepository classStatusRepository;
    private final UserRepository userRepository;
    private final MaterialRepository materialRepository;

    @PreAuthorize("hasAnyAuthority('ADMIN', 'ROLE_ADMIN')")
    @GetMapping
    public ResponseEntity<?> getAllClasses(){
        List<ClassJpaEntity> allClasses = classRepository.findAll();
        List<Map<String, Object>> responseList = new ArrayList<>();

        for (ClassJpaEntity cls : allClasses) {
            Map<String, Object> classMap = new HashMap<>();

            classMap.put("id", cls.getId());
            classMap.put("className", cls.getClassName());
            classMap.put("maxStudent", cls.getMaxStudent());

            // Level và Status (Áp dụng đúng hàm getNameLevel và getNameClassStatus của bạn)
            if (cls.getLevel() != null) {
                classMap.put("level", Map.of("levelName", cls.getLevel().getNameLevel()));
            }
            if (cls.getStatusClass() != null) {
                classMap.put("statusClass", Map.of("statusName", cls.getStatusClass().getNameClassStatus()));
            }

            // Giáo viên
            if (cls.getMainEnglishTeacher() != null) {
                classMap.put("mainEnglishTeacher", Map.of("username", cls.getMainEnglishTeacher().getUsername()));
            }
            if (cls.getHomeroomTeacher() != null) {
                classMap.put("homeroomTeacher", Map.of("username", cls.getHomeroomTeacher().getUsername()));
            }

            // Tính sĩ số hiện tại
            int currentStudents = (cls.getStudents() != null) ? cls.getStudents().size() : 0;
            classMap.put("currentStudents", currentStudents);

            responseList.add(classMap);
        }

        return ResponseEntity.ok(responseList);
    }
    // 1. api lay data cho dropdown
    @GetMapping("/form-data")
    public ResponseEntity<?> getFormData(){
        return ResponseEntity.ok(Map.of(
                "levels", levelRepository.findAll(),
                "statuses", classStatusRepository.findAll()
        ));
    }
    @PreAuthorize("hasAnyAuthority('ADMIN', 'ROLE_ADMIN')")
    @PostMapping("/create")
    public ResponseEntity<?> createClass(@RequestBody Map<String, Object> payload) {
        try {
            // 1. Đọc dữ liệu an toàn (Chống lỗi NullPointer và ClassCast)
            String className = payload.get("className").toString();
            Long levelId = Long.valueOf(payload.get("levelId").toString());
            Long maxStudent = Long.valueOf(payload.get("maxStudent").toString());
            Long statusId = Long.valueOf(payload.get("statusId").toString());
            String note = payload.get("note") != null ? payload.get("note").toString() : null;

            List<?> rawStudentIds = (List<?>) payload.get("studentIds");
            List<Long> studentIds = new ArrayList<>();
            if (rawStudentIds != null){
                studentIds = rawStudentIds.stream().map(id -> Long.valueOf(id.toString())).toList();
            }
            if (studentIds.size() > maxStudent){
                return ResponseEntity.badRequest().body(Map.of("message",
                        "Lỗi: Số lượng học sinh (" + studentIds.size() + ") vượt quá sĩ số tối đa của lớp (" + maxStudent + ")!"));
            }

            Object hrIdObj = payload.get("homeroomTeacherId");
            Long homeroomTeacherId = (hrIdObj != null && !hrIdObj.toString().trim().isEmpty())
                    ? Long.valueOf(hrIdObj.toString()) : null;

            Long mainEnglishTeacherId = Long.valueOf(payload.get("mainEnglishTeacherId").toString());
            LocalDate startDate = LocalDate.parse(payload.get("startDate").toString());
            int totalSessions = Integer.parseInt(payload.get("totalSessions").toString());

            // Chuyển mọi thứ thành String rồi mới parse ra Long
            List<?> rawSlotIds = (List<?>) payload.get("slotIds");
            List<Long> slotIds = new ArrayList<>();
            if (rawSlotIds != null) {
                slotIds = rawSlotIds.stream().map(id -> Long.valueOf(id.toString())).toList();
            }

            // 2. Khởi tạo Entity Lớp học
            ClassJpaEntity newClass = new ClassJpaEntity();
            newClass.setClassName(className);
            newClass.setMaxStudent(maxStudent);
            newClass.setNote(note);
            newClass.setLevel(levelRepository.findById(levelId).orElseThrow());
            newClass.setStatusClass(classStatusRepository.findById(statusId).orElseThrow());

            UserJpaEntity mainEnglishTeacher = userRepository.findById(mainEnglishTeacherId).orElseThrow();
            newClass.setMainEnglishTeacher(mainEnglishTeacher);

            if (homeroomTeacherId != null) {
                newClass.setHomeroomTeacher(userRepository.findById(homeroomTeacherId).orElseThrow());
            }
            if (!studentIds.isEmpty()){
                Set<UserJpaEntity> selectedStudents = new HashSet<>(userRepository.findAllById(studentIds));
                newClass.setStudents(selectedStudents);
            }
            classRepository.save(newClass);

            // 3. THUẬT TOÁN SINH LỊCH HỌC
            if (!slotIds.isEmpty()) {
                List<TeacherAvailabilityJpaEntity> selectedSlots = teacherAvailabilityRepository.findAllById(slotIds);

                List<ClassSessionJpaEntity> sessionsToSave = new ArrayList<>();
                LocalDate currentDate = startDate;
                int sessionsCreated = 0;

                while (sessionsCreated < totalSessions) {
                    DayOfWeek currentDayOfWeek = currentDate.getDayOfWeek();

                    for (TeacherAvailabilityJpaEntity slot : selectedSlots) {
                        if (slot.getDayOfWeek() == currentDayOfWeek) {
                            if (sessionsCreated >= totalSessions) break;

                            ClassSessionJpaEntity session = new ClassSessionJpaEntity();
                            session.setClassEntity(newClass);
                            session.setTeacher(mainEnglishTeacher);
                            session.setSessionDate(currentDate);
                            session.setStartTime(slot.getStartTime());
                            session.setEndTime(slot.getEndTime());

                            // Lưu ý: Đảm bảo Entity của bạn viết đúng tên hàm setStatus (hiện tại trong code của bạn đang là setStatuss)
                            //session.setStatuss(SessionStatusEnum.PENDING);
                            session.setStatuss(SessionStatusEnum.ONGOING);

                            sessionsToSave.add(session);
                            sessionsCreated++;
                        }
                    }
                    currentDate = currentDate.plusDays(1);
                }
                classSessionRepository.saveAll(sessionsToSave);
            }

            return ResponseEntity.ok(Map.of("message", "Tạo lớp, gán " + studentIds.size() + " học sinh và rải " + totalSessions + " buổi học thành công!"));

        } catch (Exception e) {
            // Ném lỗi thật ra Console để dễ debug nếu còn vướng
            e.printStackTrace();
            return ResponseEntity.internalServerError().body(Map.of("message", "Lỗi Server: " + e.getMessage()));
        }
    }
    @PreAuthorize("hasAnyAuthority('ADMIN', 'ROLE_ADMIN')")
    @PutMapping("/{classId}/materials")
    public ResponseEntity<?> assignMaterialsToClass(@PathVariable Long classId, @RequestBody Map<String, List<Long>> payload){
        List<Long> materialIds = payload.get("materialIds");
        if (materialIds == null){
            return ResponseEntity.badRequest().body(Map.of("message", "Danh sách materialIds không được để trống!"));
        }
        ClassJpaEntity classEntity = classRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy lớp học voi ID: " + classId));
        List<MaterialJpaEntity> materials = materialRepository.findAllById(materialIds);
        // classEntity.setMaterials(new HashSet<>(materials));
        classRepository.save(classEntity);
        return ResponseEntity.ok(Map.of("message", "Đã cập nhật tài liệu cho lớp học thành công!"));
    }
    @PreAuthorize("hasAnyAuthority('ADMIN', 'ROLE_ADMIN')")
    @PostMapping("/{classId}/change-teacher")
    public ResponseEntity<?> changeClassTeacher(
            @PathVariable Long classId,
            @RequestBody Map<String, Long> payload) {

        Long newTeacherId = payload.get("newTeacherId");

        ClassJpaEntity cls = classRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy lớp học!"));

        UserJpaEntity newTeacher = userRepository.findById(newTeacherId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy giáo viên!"));

        // 1. Cập nhật GVTA mới cho lớp
        cls.setMainEnglishTeacher(newTeacher);
        classRepository.save(cls);

        // 2. TỰ ĐỘNG CẬP NHẬT CA HỌC: Đổi GV cho các buổi học TƯƠNG LAI
        List<ClassSessionJpaEntity> futureSessions = classSessionRepository.findByClassEntity_IdAndStatuss(cls.getId(), SessionStatusEnum.PENDING);
        for (ClassSessionJpaEntity session : futureSessions) {
            session.setTeacher(newTeacher);
        }
        classSessionRepository.saveAll(futureSessions);

        return ResponseEntity.ok(Map.of("message", "Đã đổi Giáo viên Tiếng Anh thành công!"));
    }
    @PreAuthorize("hasAuthority('ADMIN') or hasAuthority('ROLE_ADMIN')")
    @PutMapping("/{classId}/name")
    public ResponseEntity<?> updateClassName(
            @PathVariable Long classId,
            @RequestBody Map<String, String> payload) {

        String newName = payload.get("className");
        if (newName == null || newName.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Tên lớp không được để trống!"));
        }

        ClassJpaEntity cls = classRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy lớp học!"));

        cls.setClassName(newName.trim());
        classRepository.save(cls);

        return ResponseEntity.ok(Map.of("message", "Cập nhật tên lớp thành công!"));
    }

}
