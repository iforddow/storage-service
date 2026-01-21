package com.iforddow.storageservice.module.object.policy.request;

import lombok.Data;

import java.util.Map;
import java.util.UUID;

@Data
public class ObjectPolicyRequest {

    private UUID bucketId;
    private String serviceName;
    private String accessType;
    private Map<String, Object> condition;

}
