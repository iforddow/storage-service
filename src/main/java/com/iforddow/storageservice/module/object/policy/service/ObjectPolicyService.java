package com.iforddow.storageservice.module.object.policy.service;

import com.iforddow.storageservice.common.exception.ResourceNotFoundException;
import com.iforddow.storageservice.module.bucket.entity.jpa.StorageBucket;
import com.iforddow.storageservice.module.bucket.repository.BucketRepository;
import com.iforddow.storageservice.module.object.policy.entity.jpa.StorageObjectPolicy;
import com.iforddow.storageservice.module.object.policy.repository.ObjectPolicyRepository;
import com.iforddow.storageservice.module.object.policy.request.ObjectPolicyRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * A service class to manage object policy-related operations.
 *
 * @author IFD
 * @since 2026-01-19
 * */
@Service
@RequiredArgsConstructor
public class ObjectPolicyService {

    private final BucketRepository bucketRepository;
    private final ObjectPolicyRepository objectPolicyRepository;

    /**
     * A method to retrieve all object policies.
     *
     * @return a list of ObjectPolicyDTO representing all object policies
     *
     * @author IFD
     * @since 2026-01-19
     * */
    @Cacheable(value = "objectPolicies", unless = "#result == null || #result.isEmpty()")
    public List<StorageObjectPolicy> getObjectPolicies() {

        return objectPolicyRepository.findAll().stream()
                .toList();
    }

    /**
     * A method to retrieve an object policy by its ID.
     *
     * @param id the UUID of the object policy
     * @return an ObjectPolicyDTO representing the object policy
     *
     * @author IFD
     * @since 2026-01-19
     * */
    @Cacheable(value = "objectPolicy", key = "#id", unless = "#result == null")
    public StorageObjectPolicy getObjectPolicy(UUID id) {

        return objectPolicyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Object policy not found"));
    }

    /**
     * A method to add a new object policy.
     *
     * @param objectPolicyRequest the request object containing policy details
     *
     * @author IFD
     * @since 2026-01-19
     * */
    @Caching(
            put = @CachePut(value = "objectPolicy", key = "#result.id", unless = "#result == null"),
            evict = @CacheEvict(value = "objectPolicies", allEntries = true)
    )
    @Transactional
    public StorageObjectPolicy addObjectPolicy(ObjectPolicyRequest objectPolicyRequest) {

        StorageBucket bucket = bucketRepository.findById(objectPolicyRequest.getBucketId())
                .orElseThrow(() -> new ResourceNotFoundException("Bucket not found"));

        StorageObjectPolicy objectPolicy = StorageObjectPolicy.builder()
                .bucket(bucket)
                .serviceName(objectPolicyRequest.getServiceName())
                .accessType(objectPolicyRequest.getAccessType())
                .condition(objectPolicyRequest.getCondition())
                .build();

        return objectPolicyRepository.save(objectPolicy);
    }

    /**
     * A method to update an existing object policy.
     *
     * @param id the UUID of the object policy
     * @param objectPolicyRequest the request object containing updated policy details
     *
     * @author IFD
     * @since 2026-01-19
     * */
    @Caching(
            put = @CachePut(value = "objectPolicy", key = "#id"),
            evict = @CacheEvict(value = "objectPolicies", allEntries = true)
    )
    @Transactional
    public StorageObjectPolicy updateObjectPolicy(UUID id, ObjectPolicyRequest objectPolicyRequest) {

        StorageObjectPolicy objectPolicy = objectPolicyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Object policy not found"));

        StorageBucket bucket = bucketRepository.findById(objectPolicyRequest.getBucketId())
                .orElseThrow(() -> new ResourceNotFoundException("Bucket not found"));

        objectPolicy.setBucket(bucket);
        objectPolicy.setServiceName(objectPolicyRequest.getServiceName());
        objectPolicy.setAccessType(objectPolicyRequest.getAccessType());
        objectPolicy.setCondition(objectPolicyRequest.getCondition());
        objectPolicy.setUpdatedAt(Instant.now());

        return objectPolicyRepository.save(objectPolicy);
    }

    /**
     * A method to delete an object policy by its ID.
     *
     * @param id the UUID of the object policy
     *
     * @author IFD
     * @since 2026-01-19
     * */
    @Caching(
        evict = {
                @CacheEvict(value = "objectPolicy", key = "#id"),
                @CacheEvict(value = "objectPolicies", allEntries = true)
        }
    )
    @Transactional
    public void deleteObjectPolicy(UUID id) {

        StorageObjectPolicy objectPolicy = objectPolicyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Object policy not found"));

        objectPolicyRepository.delete(objectPolicy);
    }

}
