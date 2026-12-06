package com.gabriel.marketplace.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;
import java.time.OffsetDateTime;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import org.hibernate.validator.constraints.br.CPF;

@MappedSuperclass
public abstract class Auditable extends CreatedAt {
    @Column(name = "updated_at")
    @Getter
    @Setter
    private OffsetDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        setCreatedAt();
        if (updatedAt == null) {
            updatedAt = OffsetDateTime.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = OffsetDateTime.now();
    }
}
