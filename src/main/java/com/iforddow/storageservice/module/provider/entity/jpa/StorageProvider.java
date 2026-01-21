package com.iforddow.storageservice.module.provider.entity.jpa;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "storage_provider")
public class StorageProvider {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "type", nullable = false)
    private String type;

    @Column(name = "endpoint", nullable = false)
    private String endpoint;

    @Column(name = "access_key_ref", nullable = false)
    private String accessKeyRef;

    @Column(name = "secret_key_ref", nullable = false)
    private String secretKeyRef;

    @Column(name = "enabled", nullable = false)
    private Boolean enabled;

    @ColumnDefault("now()")
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;
    @ColumnDefault("false")

    @Column(name = "is_active", nullable = false)
    private Boolean isActive;


}