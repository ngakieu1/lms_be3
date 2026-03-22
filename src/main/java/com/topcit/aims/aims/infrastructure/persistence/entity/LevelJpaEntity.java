package com.topcit.aims.aims.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "levels")
@Data
public class LevelJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "name_level", nullable = false, unique = true, length = 50)
    private String nameLevel;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNameLevel() {
        return nameLevel;
    }

    public void setNameLevel(String nameLevel) {
        this.nameLevel = nameLevel;
    }

    public LevelJpaEntity(Long id, String nameLevel) {
        this.id = id;
        this.nameLevel = nameLevel;
    }
    public LevelJpaEntity() {
    }
}
