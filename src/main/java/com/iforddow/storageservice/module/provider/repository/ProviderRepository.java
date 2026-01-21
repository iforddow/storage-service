package com.iforddow.storageservice.module.provider.repository;

import com.iforddow.storageservice.module.provider.entity.jpa.StorageProvider;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ProviderRepository extends JpaRepository<StorageProvider, UUID> {
}
