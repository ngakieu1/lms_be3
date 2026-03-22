package com.topcit.aims.aims.infrastructure.persistence.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.jsonwebtoken.lang.Classes;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalTime;


@Entity
@Table(
        name = "sessions",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"class_id", "session_date", "start_time"})
        },
        indexes = {
                @Index(name = "idx_teacher_date", columnList = "teacher_id, session_date"),
                @Index(name = "idx_class_date", columnList = "class_id, session_date")
        }
)
public class ClassSessionJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "lesson_no")
    private Long lessonNo;

    @Column(name = "room_id", length = 500)
    private String roomId;

    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "class_id")
    private ClassJpaEntity classEntity;

    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "teacher_id")
    private UserJpaEntity teacher;

    @Column(name = "session_date")
    private LocalDate sessionDate;

    @Column(name = "start_time")
    private LocalTime startTime;

    @Column(name = "end_time")
    private LocalTime endTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "statuss")
    private SessionStatusEnum statuss;

    @Column(name = "confirmed_by_homeroom")
    private Boolean confirmedByHomeroom = false;
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getLessonNo() {
        return lessonNo;
    }

    public void setLessonNo(Long lessonNo) {
        this.lessonNo = lessonNo;
    }

    public String getRoomId() {
        return roomId;
    }

    public void setRoomId(String roomId) {
        this.roomId = roomId;
    }

    public ClassJpaEntity getClassEntity() {
        return classEntity;
    }

    public void setClassEntity(ClassJpaEntity classEntity) {
        this.classEntity = classEntity;
    }

    public UserJpaEntity getTeacher() {
        return teacher;
    }

    public void setTeacher(UserJpaEntity teacher) {
        this.teacher = teacher;
    }

    public LocalDate getSessionDate() {
        return sessionDate;
    }

    public void setSessionDate(LocalDate sessionDate) {
        this.sessionDate = sessionDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    public SessionStatusEnum getStatuss() {
        return statuss;
    }

    public void setStatuss(SessionStatusEnum statuss) {
        this.statuss = statuss;
    }

    public Boolean getConfirmedByHomeroom() {
        return confirmedByHomeroom;
    }

    public void setConfirmedByHomeroom(Boolean confirmedByHomeroom) {
        this.confirmedByHomeroom = confirmedByHomeroom;
    }

    public ClassSessionJpaEntity(Long id, Long lessonNo, String roomId, ClassJpaEntity classEntity, UserJpaEntity teacher, LocalDate sessionDate, LocalTime startTime, LocalTime endTime, SessionStatusEnum statuss, Boolean confirmedByHomeroom) {
        this.id = id;
        this.lessonNo = lessonNo;
        this.roomId = roomId;
        this.classEntity = classEntity;
        this.teacher = teacher;
        this.sessionDate = sessionDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.statuss = statuss;
        this.confirmedByHomeroom = confirmedByHomeroom;
    }

    public ClassSessionJpaEntity() {
    }
}
