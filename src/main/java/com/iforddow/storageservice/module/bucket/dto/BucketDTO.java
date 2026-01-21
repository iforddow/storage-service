package com.iforddow.storageservice.module.bucket.dto;

import com.iforddow.storageservice.module.bucket.entity.jpa.StorageBucket;
import com.iforddow.storageservice.module.provider.dto.ProviderDTO;
import com.iforddow.storageservice.module.provider.entity.jpa.StorageProvider;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

/**
 * A Data Transfer Object (DTO) representing a storage bucket.
 *
 * @author IFD
 * @since 2026-01-18
 * */
public record BucketDTO(UUID id, ProviderDTO provider, String name, String logicalName, String defaultAccess, Boolean versioning, Boolean encryption,
                        String publicBaseUrl, Boolean enabled, Instant createdAt, Instant updatedAt) implements Serializable {

    /**
     * A constructor that creates a BucketDTO from a StorageBucket entity.
     *
     * @param storageBucket the StorageBucket entity
     *
     * @author IFD
     * @since 2026-01-18
     * */
    public BucketDTO(StorageBucket storageBucket) {
        this(
            storageBucket.getId(),
            new ProviderDTO(storageBucket.getProvider()),
            storageBucket.getName(),
            storageBucket.getLogicalName(),
            storageBucket.getDefaultAccess(),
            storageBucket.getVersioning(),
            storageBucket.getEncryption(),
            storageBucket.getPublicBaseUrl(),
            storageBucket.getEnabled(),
            storageBucket.getCreatedAt(),
            storageBucket.getUpdatedAt()
        );
    }

}
