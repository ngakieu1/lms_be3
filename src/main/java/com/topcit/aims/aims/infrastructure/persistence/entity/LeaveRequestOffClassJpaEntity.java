package com.topcit.aims.aims.infrastructure.persistence.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;


@Entity
@Table(name = "leave_requests")
public class LeaveRequestOffClassJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Phân loại: Xin nghỉ LỚP (LEAVE_CLASS) hay Xin nghỉ BUỔI (LEAVE_SESSION)
    @Column(name = "request_type", length = 50)
    private String requestType;

    @Column(name = "reason", columnDefinition = "TEXT", nullable = false)
    private String reason;

    @Column(name = "proof_url", length = 1000)
    private String proofUrl;

    // Trạng thái: PENDING, APPROVED, REJECTED
    @Enumerated(EnumType.STRING)
    @Column(name = "statuss", length = 20)
    private OffClassRQStatusEnum status;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "teacher_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private UserJpaEntity teacher;

    // Trỏ đến Lớp học (Nếu là xin nghỉ lớp)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "class_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private ClassJpaEntity classEntity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private ClassSessionJpaEntity session;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRequestType() {
        return requestType;
    }

    public void setRequestType(String requestType) {
        this.requestType = requestType;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getProofUrl() {
        return proofUrl;
    }

    public void setProofUrl(String proofUrl) {
        this.proofUrl = proofUrl;
    }

    public OffClassRQStatusEnum getStatus() {
        return status;
    }

    public void setStatus(OffClassRQStatusEnum status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public UserJpaEntity getTeacher() {
        return teacher;
    }

    public void setTeacher(UserJpaEntity teacher) {
        this.teacher = teacher;
    }

    public ClassJpaEntity getClassEntity() {
        return classEntity;
    }

    public void setClassEntity(ClassJpaEntity classEntity) {
        this.classEntity = classEntity;
    }

    public ClassSessionJpaEntity getSession() {
        return session;
    }

    public void setSession(ClassSessionJpaEntity session) {
        this.session = session;
    }

    public LeaveRequestOffClassJpaEntity(){}
    public LeaveRequestOffClassJpaEntity(Long id, String requestType, String reason, String proofUrl, OffClassRQStatusEnum status, LocalDateTime createdAt, UserJpaEntity teacher, ClassJpaEntity classEntity, ClassSessionJpaEntity session) {
        this.id = id;
        this.requestType = requestType;
        this.reason = reason;
        this.proofUrl = proofUrl;
        this.status = status;
        this.createdAt = createdAt;
        this.teacher = teacher;
        this.classEntity = classEntity;
        this.session = session;
    }
}
