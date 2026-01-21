package com.iforddow.storageservice.module.object.policy.repository;

import com.iforddow.storageservice.module.object.policy.entity.jpa.StorageObjectPolicy;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ObjectPolicyRepository extends JpaRepository<StorageObjectPolicy, UUID> {
}
