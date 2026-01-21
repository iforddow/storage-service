package com.iforddow.storageservice.common.utility;

import com.iforddow.infisicalprovider.entity.InfisicalProvider;
import com.iforddow.infisicalprovider.entity.SecretManager;
import com.infisical.sdk.models.Secret;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * A utility class for secret management.
 *
 * @author IFD
 * @since 2026-01-19
 * */
@Component
@Slf4j
@RequiredArgsConstructor
public class SecretUtility {

    private final InfisicalProvider infisicalProvider;
    private final SecretManager secretManager;

    /**
     * A method to validate if a secret exists in the secret manager or Infisical.
     *
     * @param key The key of the secret to validate.
     * @return true if the secret exists, false otherwise.
     *
     * @author IFD
     * @since 2026-01-19
     * */
    public boolean validateSecretExists(String key) {

        if(secretManager.hasSecret(key)) {
            return true;
        }

        try {
            Secret secret = new InfisicalProvider.SecretBuilder(key)
                    .getSecret(infisicalProvider);

            secretManager.addSecret(secret.getSecretKey(), secret.getSecretValue());
            return true;
        } catch (Exception e) {
            log.debug("Failed to fetch secret '{}' from Infisical: {}", key, e.getMessage());
            return false;
        }
    }

}
