package com.iforddow.storageservice.module.provider.validation;

import com.iforddow.storageservice.common.utility.ProviderType;
import com.iforddow.storageservice.common.utility.SecretUtility;
import com.iforddow.storageservice.module.provider.entity.jpa.StorageProvider;
import com.iforddow.storageservice.module.provider.repository.ProviderRepository;
import com.iforddow.storageservice.module.provider.request.ProviderRequest;
import com.iforddow.storageservice.module.provider.utility.ProviderUtility;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * A validator class to validate storage providers.
 *
 * @author IFD
 * @since 2026-01-19
 * */
@Component
@RequiredArgsConstructor
public class ProviderValidator {

    private final SecretUtility secretUtility;
    private final ProviderUtility providerUtility;
    private final ProviderRepository providerRepository;

    /**
     * A method to validate a storage provider.
     *
     * @param providerRequest the request object containing provider details
     * @return a list of error messages, empty if valid
     *
     * @author IFD
     * @since 2026-01-19
     * */
    public List<String> isProviderValid(ProviderRequest providerRequest) {

        List<String> errors = new ArrayList<>();
        List<StorageProvider> existingProviders = providerRepository.findAll();

        // Step 1: Validate type

        // Check that the correct type is provided
        boolean vaildType = false;

        for(ProviderType type : ProviderType.values()) {
            if(type.name().equalsIgnoreCase(providerRequest.getType())) {
                vaildType = true;
                break;
            }
        }

        if(!vaildType) {
            errors.add("Provider type is not supported. Supported types are: dev, staging, prod.");
        }

        // Return early errors as the type is invalid
        if(!errors.isEmpty()) {
            return errors;
        }

        // Step 2: Make sure no duplicate types and names exist

        // Check for duplicate provider types and names (only one of each type and name allowed)
        for(StorageProvider existingProvider : existingProviders) {
            boolean valid = true;

            if(existingProvider.getType().equals(providerRequest.getType())) {
                errors.add("A provider with the type '" + providerRequest.getType() + "' already exists.");
                valid = false;
            }
            if(existingProvider.getName().equals(providerRequest.getName())) {
                errors.add("A provider with the name '" + providerRequest.getName() + "' already exists.");
                valid = false;
            }

            if(!valid) {
                break;
            }
        }

        // Return early errors as a duplicate type was found
        if(!errors.isEmpty()) {
            return errors;
        }

        // Step 3: Validate secret keys and connection

        // Check to make sure secret keys exist
        if(!secretUtility.validateSecretExists(providerRequest.getAccessKeyRef()) || !secretUtility.validateSecretExists(providerRequest.getSecretKeyRef())) {
            errors.add("Access Key or Secret Key Not Found in Secret Manager and Infisical");
        }

        // Verify connection
        if(!providerUtility.verifyConnection(providerRequest.getAccessKeyRef(), providerRequest.getSecretKeyRef(),
                providerRequest.getEndpoint())) {
            errors.add("Connection Test Failed: Please verify the provided credentials and endpoint.");
        }

        return errors;
    }

}
