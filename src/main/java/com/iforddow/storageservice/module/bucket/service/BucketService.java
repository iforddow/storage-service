package com.iforddow.storageservice.module.bucket.service;

import com.iforddow.storageservice.common.exception.BadRequestException;
import com.iforddow.storageservice.common.exception.ResourceNotFoundException;
import com.iforddow.storageservice.module.bucket.entity.jpa.StorageBucket;
import com.iforddow.storageservice.module.bucket.repository.BucketRepository;
import com.iforddow.storageservice.module.bucket.request.BucketRequest;
import com.iforddow.storageservice.module.provider.entity.jpa.StorageProvider;
import com.iforddow.storageservice.module.provider.repository.ProviderRepository;
import com.iforddow.storageservice.module.provider.service.ProviderService;
import com.iforddow.storageservice.module.provider.utility.ProviderUtility;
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
 * A service class to handle bucket-related business logic.
 *
 * @author IFD
 * @since 2026-01-18
 * */
@Service
@RequiredArgsConstructor
public class BucketService {

    private final ProviderUtility providerUtility;
    private final ProviderRepository providerRepository;
    private final BucketRepository bucketRepository;

    /**
     * A method to retrieve all storage buckets.
     *
     * @return A list of BucketDTO representing all storage buckets.
     *
     * @author IFD
     * @since 2026-01-19
     * */
    @Cacheable(value = "bucketsCache", unless = "#result == null || #result.isEmpty()")
    public List<StorageBucket> getBuckets() {
        return bucketRepository.findAll()
                .stream().toList();
    }

    /**
     * A method to retrieve a storage bucket by its ID.
     *
     * @param id The UUID of the storage bucket.
     * @return A BucketDTO representing the storage bucket.
     *
     * @author IFD
     * @since 2026-01-19
     * */
    @Cacheable(value = "bucketCache", key = "#id", unless = "#result == null")
    public StorageBucket getBucket(UUID id) {
        return bucketRepository.findById(id).orElseThrow(()
                -> new ResourceNotFoundException("Bucket not found"));
    }

    /**
     * A method to add a new storage bucket.
     *
     * @param bucketRequest The request object containing bucket details.
     *
     * @author IFD
     * @since 2026-01-18
     * */
    @Caching(
            put = @CachePut(value = "bucketCache", key = "#result.id"),
            evict = @CacheEvict(value = "bucketsCache", allEntries = true)
    )
    @Transactional
    public StorageBucket addBucket(BucketRequest bucketRequest) {

        StorageProvider storageProvider = providerRepository.findById(bucketRequest.getProviderId()).orElseThrow(()
                -> new ResourceNotFoundException("Provider not found"));

        if(!providerUtility.verifyConnection(storageProvider)) {
            throw new BadRequestException("Unable to connect to the storage provider at this time.");
        }



        //Should validate bucket

        StorageBucket storageBucket = StorageBucket.builder()
                .provider(storageProvider)
                .name(bucketRequest.getName())
                .logicalName(bucketRequest.getLogicalName())
                .defaultAccess(bucketRequest.getDefaultAccess())
                .versioning(bucketRequest.getVersioning())
                .encryption(bucketRequest.getEncryption())
                .publicBaseUrl(bucketRequest.getPublicBaseUrl())
                .enabled(bucketRequest.getEnabled())
                .build();

        return bucketRepository.save(storageBucket);
    }

    /**
     * A method to update an existing storage bucket.
     *
     * @param bucketId The ID of the bucket to update.
     * @param bucketRequest The request object containing updated bucket details.
     *
     * @author IFD
     * @since 2026-01-25
     * */
    @Caching(
            put = @CachePut(value = "bucketCache", key = "#bucketId"),
            evict = @CacheEvict(value = "bucketsCache", allEntries = true)
    )
    @Transactional
    public StorageBucket updateBucket(UUID bucketId, BucketRequest bucketRequest) {

        StorageBucket storageBucket = bucketRepository.findById(bucketId).orElseThrow(()
                -> new ResourceNotFoundException("Bucket not found"));

        if (bucketRequest.getProviderId() != null) {
            StorageProvider storageProvider = providerRepository.findById(bucketRequest.getProviderId()).orElseThrow(()
                    -> new ResourceNotFoundException("Provider not found"));
            storageBucket.setProvider(storageProvider);
        }

        storageBucket.setName(bucketRequest.getName());
        storageBucket.setLogicalName(bucketRequest.getLogicalName());
        storageBucket.setDefaultAccess(bucketRequest.getDefaultAccess());
        storageBucket.setVersioning(bucketRequest.getVersioning());
        storageBucket.setEncryption(bucketRequest.getEncryption());
        storageBucket.setPublicBaseUrl(bucketRequest.getPublicBaseUrl());
        storageBucket.setEnabled(bucketRequest.getEnabled());
        storageBucket.setUpdatedAt(Instant.now());

        return bucketRepository.save(storageBucket);
    }

    /**
     * A method to delete a storage bucket.
     *
     * @param bucketId The ID of the bucket to delete.
     *
     * @author IFD
     * @since 2026-01-25
     * */
    @Caching(
            evict = {
                    @CacheEvict(value = "bucketCache", key = "#bucketId"),
                    @CacheEvict(value = "bucketsCache", allEntries = true)
            }
    )
    @Transactional
    public void deleteBucket(UUID bucketId) {

        StorageBucket storageBucket = bucketRepository.findById(bucketId).orElseThrow(()
                -> new ResourceNotFoundException("Bucket not found"));

        bucketRepository.delete(storageBucket);
    }

}
