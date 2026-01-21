package com.iforddow.storageservice.module.provider.controller;

import com.iforddow.storageservice.module.provider.dto.ProviderDTO;
import com.iforddow.storageservice.module.provider.request.ProviderRequest;
import com.iforddow.storageservice.module.provider.service.ProviderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * A controller to manage storage providers.
 *
 * @author IFD
 * @since 2026-01-18
 * */
@RestController
@RequestMapping("/provider")
@RequiredArgsConstructor
public class ProviderController {

    private final ProviderService providerService;

    /**
     * An endpoint to get all storage providers.
     *
     * @author IFD
     * @since 2026-01-18
     * */
    @GetMapping("/all")
    public ResponseEntity<List<ProviderDTO>> getProviders() {

        return ResponseEntity.ok(providerService.getProviders());
    }

    /**
     * An endpoint to get a storage provider by its ID.
     *
     * @param id the UUID of the provider
     *
     * @author IFD
     * @since 2026-01-18
     * */
    @GetMapping
    public ResponseEntity<ProviderDTO> getProvider(@RequestParam UUID id) {

        return ResponseEntity.ok(providerService.getProvider(id));
    }

    /**
     * An endpoint to add a new storage provider.
     *
     * @param providerRequest the request object containing provider details
     *
     * @author IFD
     * @since 2026-01-18
     * */
    @PostMapping
    public ResponseEntity<ProviderDTO> addProvider(@RequestBody ProviderRequest providerRequest) {

        return ResponseEntity.ok(providerService.addProvider(providerRequest));
    }

    /**
     * An endpoint to edit an existing storage provider.
     *
     * @param id the UUID of the provider to edit
     * @param providerRequest the request object containing updated provider details
     *
     * @author IFD
     * @since 2026-01-18
     * */
    @PatchMapping
    public ResponseEntity<ProviderDTO> updateProvider(@RequestParam UUID id, @RequestBody ProviderRequest providerRequest) {

        return ResponseEntity.ok(providerService.updateProvider(id, providerRequest));
    }

    /**
     * An endpoint to delete a storage provider.
     *
     * @param id the UUID of the provider to delete
     *
     * @author IFD
     * @since 2026-01-10
     * */
    @DeleteMapping
    public ResponseEntity<?> deleteProvider(@RequestParam UUID id) {
        providerService.deleteProvider(id);

        return ResponseEntity.noContent().build();
    }

}
