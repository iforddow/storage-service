package com.iforddow.storageservice.module.provider.request;

import lombok.Data;

@Data
public class ProviderRequest {

    private String name;
    private String type;
    private String endpoint;
    private String accessKeyRef;
    private String secretKeyRef;
    private Boolean enabled;
    private Boolean isActive;

}
