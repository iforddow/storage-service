package com.iforddow.storageservice.module.bucket.entity.jpa;

import com.iforddow.storageservice.module.provider.entity.jpa.StorageProvider;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "storage_bucket")
public class StorageBucket {
    @Id
    @ColumnDefault("uuid_generate_v4()")
    @Column(name = "id", nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "provider_id", nullable = false)
    private StorageProvider provider;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "logical_name", nullable = false)
    private String logicalName;

    @Column(name = "default_access", nullable = false)
    private String defaultAccess;

    @Column(name = "versioning", nullable = false)
    private Boolean versioning;

    @Column(name = "encryption", nullable = false)
    private Boolean encryption;

    @Column(name = "public_base_url")
    private String publicBaseUrl;

    @Column(name = "enabled", nullable = false)
    private Boolean enabled;

    @ColumnDefault("now()")
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;


}