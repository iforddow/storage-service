package com.iforddow.storageservice.module.bucket.request;

import lombok.Data;

import java.util.UUID;

@Data
public class BucketRequest {

    private UUID providerId;
    private String name;
    private String logicalName;
    private String defaultAccess;
    private Boolean versioning;
    private Boolean encryption;
    private String publicBaseUrl;
    private Boolean enabled;

}
