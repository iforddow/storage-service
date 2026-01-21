package com.iforddow.storageservice.module.object.policy.entity.jpa;

import com.iforddow.storageservice.module.bucket.entity.jpa.StorageBucket;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.hibernate.type.SqlTypes;

import java.io.Serializable;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "storage_object_policy")
public class StorageObjectPolicy {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "bucket_id", nullable = false)
    private StorageBucket bucket;

    @Column(name = "service_name", nullable = false)
    private String serviceName;

    @Column(name = "access_type", nullable = false)
    private String accessType;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "condition")
    private Map<String, Object> condition;

    @ColumnDefault("now()")
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

}