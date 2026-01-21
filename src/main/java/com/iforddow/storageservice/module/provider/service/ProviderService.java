package com.iforddow.storageservice.module.provider.service;

import com.iforddow.storageservice.common.exception.BadRequestException;
import com.iforddow.storageservice.common.exception.ResourceNotFoundException;
import com.iforddow.storageservice.module.provider.dto.ProviderDTO;
import com.iforddow.storageservice.module.provider.entity.jpa.StorageProvider;
import com.iforddow.storageservice.module.provider.repository.ProviderRepository;
import com.iforddow.storageservice.module.provider.request.ProviderRequest;
import com.iforddow.storageservice.module.provider.validation.ProviderValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
 * A service class to manage storage providers.
 *
 * @author IFD
 * @since 2026-01-18
 * */
@Service
@Slf4j
@RequiredArgsConstructor
public class ProviderService {

    private final ProviderRepository providerRepository;
    private final ProviderValidator providerValidator;

    /**
     * A method to get all storage providers.
     *
     * @author IFD
     * @since 2026-01-18
     * */
    @Cacheable(value = "providersCache", unless = "#result == null || #result.isEmpty()")
    public List<ProviderDTO> getProviders() {

        return providerRepository.findAll().stream().map(ProviderDTO::new).toList();
    }

    /**
     * A method to get a storage provider by its ID.
     *
     * @param id the UUID of the provider
     *
     * @author IFD
     * @since 2026-01-18
     * */
    @Cacheable(value = "providerCache", key = "#id", unless = "#result == null")
    public ProviderDTO getProvider(UUID id) {


        return providerRepository.findById(id).map(ProviderDTO::new)
                .orElseThrow(() -> new RuntimeException("Provider not found"));
    }

    /**
     * A method to add a new storage provider.
     *
     * @param providerRequest the request object containing provider details
     *
     * @author IFD
     * @since 2026-01-18
     * */
    @Caching(
            put = @CachePut(value = "providerCache", key = "#result.id", unless = "#result == null"),
            evict = @CacheEvict(value = "providersCache", allEntries = true)
    )
    @Transactional
    public ProviderDTO addProvider(ProviderRequest providerRequest) {

        List<String> errors = providerValidator.isProviderValid(providerRequest);

        if(!errors.isEmpty()) {
            throw new BadRequestException("Invalid provider data: " + String.join(", ", errors));
        }

        StorageProvider storageProvider = StorageProvider.builder()
                .name(providerRequest.getName())
                .type(providerRequest.getType())
                .endpoint(providerRequest.getEndpoint())
                .accessKeyRef(providerRequest.getAccessKeyRef())
                .secretKeyRef(providerRequest.getSecretKeyRef())
                .enabled(providerRequest.getEnabled())
                .isActive(providerRequest.getIsActive())
                .build();

        StorageProvider savedProvider = providerRepository.save(storageProvider);

        return new ProviderDTO(savedProvider);
    }

    /**
     * A method to edit an existing storage provider.
     *
     * @param id the UUID of the provider to edit
     * @param providerRequest the request object containing updated provider details
     *
     * @author IFD
     * @since 2026-01-18
     * */
    @Caching(
            put = @CachePut(value = "providerCache", key = "#id"),
            evict = @CacheEvict(value = "providersCache", allEntries = true)
    )
    @Transactional
    public ProviderDTO updateProvider(UUID id, ProviderRequest providerRequest) {

        StorageProvider storageProvider = providerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Provider not found"));

        List<String> errors = providerValidator.isProviderValid(providerRequest);

        if(!errors.isEmpty()) {
            throw new BadRequestException("Invalid provider data: " + String.join(", ", errors));
        }

        storageProvider.setName(providerRequest.getName());
        storageProvider.setType(providerRequest.getType());
        storageProvider.setEndpoint(providerRequest.getEndpoint());
        storageProvider.setAccessKeyRef(providerRequest.getAccessKeyRef());
        storageProvider.setSecretKeyRef(providerRequest.getSecretKeyRef());
        storageProvider.setEnabled(providerRequest.getEnabled());
        storageProvider.setIsActive(providerRequest.getIsActive());
        storageProvider.setUpdatedAt(Instant.now());

        StorageProvider savedProvider = providerRepository.save(storageProvider);

        return new ProviderDTO(savedProvider);
    }

    /**
     * A method to delete a storage provider.
     *
     * @param id the UUID of the provider to delete
     *
     * @author IFD
     * @since 2026-01-18
     * */
    @Caching(evict = {
            @CacheEvict(value = "providerCache", key = "#id"),
            @CacheEvict(value = "providersCache")
    })
    @Transactional
    public void deleteProvider(UUID id) {

        StorageProvider storageProvider = providerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Provider not found"));

        providerRepository.delete(storageProvider);
    }

}
