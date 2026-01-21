package com.iforddow.storageservice.module.bucket.repository;

import com.iforddow.storageservice.module.bucket.entity.jpa.StorageBucket;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface BucketRepository extends JpaRepository<StorageBucket, UUID> {
}
