package com.iforddow.storageservice.module.provider.utility;

import com.iforddow.infisicalprovider.entity.SecretManager;
import com.iforddow.storageservice.common.utility.SecretUtility;
import com.iforddow.storageservice.module.provider.entity.jpa.StorageProvider;
import com.iforddow.storageservice.module.provider.repository.ProviderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;

import java.net.URI;
import java.util.List;

/**
 * A utility class for storage providers.
 *
 * @author IFD
 * @since 2026-01-19
 * */
@Component
@Slf4j
@RequiredArgsConstructor
public class ProviderUtility {

    private final SecretUtility secretUtility;
    private final SecretManager secretManager;
    private final ProviderRepository providerRepository;

    /**
     * A method to verify the connection to a storage provider.
     *
     * @param provider The storage provider.
     * @return true if the connection is successful, false otherwise.
     *
     * @author IFD
     * @since 2026-01-19
     * */
    public boolean verifyConnection(StorageProvider provider) {
        return verifyConnection(
                provider.getAccessKeyRef(),
                provider.getSecretKeyRef(),
                provider.getEndpoint()
        );
    }

    /**
     * A method to verify the connection to a storage provider.
     *
     * @param accessKeyRef The access key reference.
     * @param secretKeyRef The secret key reference.
     * @param endpoint The endpoint URL.
     * @return true if the connection is successful, false otherwise.
     *
     * @author IFD
     * @since 2026-01-20
     * */
    public boolean verifyConnection(String accessKeyRef, String secretKeyRef, String endpoint) {
        try {

            if(!secretUtility.validateSecretExists(accessKeyRef) || !secretUtility.validateSecretExists(secretKeyRef)) {
                log.error("Secret Key or Access Key Not Found in Secret Manager and Infisical");
                return false;
            }

            AwsBasicCredentials awsBasicCredentials = AwsBasicCredentials.create(
                    secretManager.getSecret(accessKeyRef),
                    secretManager.getSecret(secretKeyRef)
            );

            S3Configuration serviceConfiguration = S3Configuration.builder()
                    .pathStyleAccessEnabled(true)
                    .build();

            try (S3Client client = S3Client.builder()
                    .credentialsProvider(StaticCredentialsProvider.create(awsBasicCredentials))
                    .endpointOverride(URI.create(endpoint))
                    .serviceConfiguration(serviceConfiguration)
                    .region(Region.US_EAST_1)
                    .build()) {

                // Do a simple operation to verify the connection, any error will indicate a failed connection
                client.listBuckets();
                return true;
            } catch (Exception e) {
                return false;
            }
        } catch (Exception e) {
            log.error("Connection test failed: {}", e.getMessage());
            return false;
        }

    }

    /**
     * A method to log the connection test results for all storage providers.
     *
     * @author IFD
     * @since 2026-01-19
     * */
    public void logTestedConnections() {

        List<StorageProvider> providers = providerRepository.findAll();

        if(providers.isEmpty()) {
            log.info("No providers found to test connections.");
            return;
        }

        StringBuilder logMessage = new StringBuilder(providers.size() + " Provider Connection Test Results:\n");

        for(StorageProvider provider : providers) {
            if(verifyConnection(provider)) {
                logMessage.append("Provider: ").append(provider.getName()).append(" - Connected").append("\n");
                continue;
            }
            logMessage.append("Provider: ").append(provider.getName()).append(" - Connection Failed").append("\n");
        }

        log.info(logMessage.toString());

    }

}
