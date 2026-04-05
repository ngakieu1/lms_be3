package com.topcit.aims.aims.infrastructure.persistence.entity;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "id")
@Entity
@Table(name = "classes")
public class ClassJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "class_name", length = 100)
    private String className;
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "level_id", nullable = false)
    private LevelJpaEntity level;
    @Column(name = "max_student", nullable = false)
    private long maxStudent;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "homeroom_teacher_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private UserJpaEntity homeroomTeacher;
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "status_class_id", nullable = false)
    private ClassStatusJpaEntity statusClass;
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(columnDefinition = "boolean default false")
    private Boolean deleted = false;

    @Column(length = 600)
    private String note;
    @ManyToOne (fetch = FetchType.LAZY)
    @JoinColumn(name = "main_english_teacher_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private UserJpaEntity mainEnglishTeacher;

    @JsonIgnore
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "class_students",
            joinColumns = @JoinColumn(name = "class_id"),
            inverseJoinColumns = @JoinColumn(name = "student_id")
    )
    private Set<UserJpaEntity> students = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "class_materials", // Tên bảng trung gian trong MySQL
            joinColumns = @JoinColumn(name = "class_id"),
            inverseJoinColumns = @JoinColumn(name = "material_id")
    )
    private Set<MaterialJpaEntity> materials = new HashSet<>();

    public Set<MaterialJpaEntity> getMaterials() {
        return materials;
    }

    public void setMaterials(Set<MaterialJpaEntity> materials) {
        this.materials = materials;
    }

    public Set<UserJpaEntity> getStudents() {
        return students;
    }

    public void setStudents(Set<UserJpaEntity> students) {
        this.students = students;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public LevelJpaEntity getLevel() {
        return level;
    }

    public void setLevel(LevelJpaEntity level) {
        this.level = level;
    }

    public long getMaxStudent() {
        return maxStudent;
    }

    public void setMaxStudent(long maxStudent) {
        this.maxStudent = maxStudent;
    }

    public UserJpaEntity getHomeroomTeacher() {
        return homeroomTeacher;
    }

    public void setHomeroomTeacher(UserJpaEntity homeroomTeacher) {
        this.homeroomTeacher = homeroomTeacher;
    }

    public ClassStatusJpaEntity getStatusClass() {
        return statusClass;
    }

    public void setStatusClass(ClassStatusJpaEntity statusClass) {
        this.statusClass = statusClass;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Boolean getDeleted() {
        return deleted;
    }

    public void setDeleted(Boolean deleted) {
        this.deleted = deleted;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public UserJpaEntity getMainEnglishTeacher() {
        return mainEnglishTeacher;
    }

    public void setMainEnglishTeacher(UserJpaEntity mainEnglishTeacher) {
        this.mainEnglishTeacher = mainEnglishTeacher;
    }


    public ClassJpaEntity(Long id, String className, LevelJpaEntity level, long maxStudent, UserJpaEntity homeroomTeacher, ClassStatusJpaEntity statusClass, LocalDateTime createdAt, LocalDateTime updatedAt, Boolean deleted, String note, UserJpaEntity mainEnglishTeacher) {
        this.id = id;
        this.className = className;
        this.level = level;
        this.maxStudent = maxStudent;
        this.homeroomTeacher = homeroomTeacher;
        this.statusClass = statusClass;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.deleted = deleted;
        this.note = note;
        this.mainEnglishTeacher = mainEnglishTeacher;
    }

    public ClassJpaEntity() {
    }
}
