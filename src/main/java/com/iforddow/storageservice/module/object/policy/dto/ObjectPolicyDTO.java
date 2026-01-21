package com.iforddow.storageservice.module.object.policy.dto;

import com.iforddow.storageservice.module.bucket.dto.BucketDTO;
import com.iforddow.storageservice.module.object.policy.entity.jpa.StorageObjectPolicy;

import java.io.Serializable;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record ObjectPolicyDTO(UUID id, BucketDTO bucket, String serviceName, String accessType,
                              Map<String, Object> condition, Instant createdAt, Instant updatedAt) implements Serializable {

    public ObjectPolicyDTO(StorageObjectPolicy objectPolicy) {
        this(
                objectPolicy.getId(),
                new BucketDTO(objectPolicy.getBucket()),
                objectPolicy.getServiceName(),
                objectPolicy.getAccessType(),
                objectPolicy.getCondition(),
                objectPolicy.getCreatedAt(),
                objectPolicy.getUpdatedAt()
        );
    }

}
