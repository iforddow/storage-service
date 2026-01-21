package com.iforddow.storageservice.module.provider.dto;

import com.iforddow.storageservice.module.provider.entity.jpa.StorageProvider;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

/**
 * A data transfer object for storage providers.
 *
 * @author IFD
 * @since 2026-01-18
 * */
public record ProviderDTO(UUID id, String name, String type, String endpoint, String accessKeyRef,
                          String secretKeyRef, Boolean enabled, Boolean isActive,
                          Instant createdAt, Instant updatedAt) implements Serializable {

    /**
     * A constructor to create a ProviderDTO from a StorageProvider entity.
     *
     * @param provider the StorageProvider entity
     *
     * @author IFD
     * @since 2026-01-18
     * */
    public ProviderDTO(StorageProvider provider) {
        this(
                provider.getId(),
                provider.getName(),
                provider.getType(),
                provider.getEndpoint(),
                provider.getAccessKeyRef(),
                provider.getSecretKeyRef(),
                provider.getEnabled(),
                provider.getIsActive(),
                provider.getCreatedAt(),
                provider.getUpdatedAt()
        );
    }

}
