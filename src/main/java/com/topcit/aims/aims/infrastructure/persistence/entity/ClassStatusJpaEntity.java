package com.topcit.aims.aims.infrastructure.persistence.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "class_status")
public class ClassStatusJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "name_class_status", nullable = false, unique = true, length = 30)
    private String nameClassStatus;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNameClassStatus() {
        return nameClassStatus;
    }

    public void setNameClassStatus(String nameClassStatus) {
        this.nameClassStatus = nameClassStatus;
    }

    public ClassStatusJpaEntity(Long id, String nameClassStatus) {
        this.id = id;
        this.nameClassStatus = nameClassStatus;
    }
    public ClassStatusJpaEntity(){}
}
