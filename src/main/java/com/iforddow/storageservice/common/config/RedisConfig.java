package com.iforddow.storageservice.common.config;

import com.iforddow.storageservice.module.bucket.dto.BucketDTO;
import com.iforddow.storageservice.module.object.policy.dto.ObjectPolicyDTO;
import com.iforddow.storageservice.module.provider.dto.ProviderDTO;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.*;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Configuration
public class RedisConfig {

    // Custom serializer for List types
        @NullMarked
        private record ListRedisSerializer<T>(ObjectMapper objectMapper,
                                              TypeReference<List<T>> typeReference) implements RedisSerializer<List<T>> {

            @Override
            public byte[] serialize(@Nullable List<T> value) {
                if (value == null) {
                    return new byte[0];
                }
                try {
                    return objectMapper.writeValueAsBytes(value);
                } catch (Exception e) {
                    throw new RuntimeException("Error serializing list", e);
                }
            }

            @Override
            public @Nullable List<T> deserialize(byte @Nullable [] bytes) {
                if (bytes == null || bytes.length == 0) {
                    return null;
                }
                try {
                    return objectMapper.readValue(bytes, typeReference);
                } catch (Exception e) {
                    throw new RuntimeException("Error deserializing list", e);
                }
            }
        }

    @Bean
    public RedisCacheManager cacheManager(RedisConnectionFactory connectionFactory, ObjectMapper objectMapper) {

        RedisCacheConfiguration defaultCacheConfig = RedisCacheConfiguration.defaultCacheConfig()
                .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(new GenericJacksonJsonRedisSerializer(objectMapper)))
                .entryTtl(Duration.ofHours(1));

        Map<String, RedisCacheConfiguration> cacheConfigs = new HashMap<>();

        // Single object serializers
        JacksonJsonRedisSerializer<ProviderDTO> providerDtoSerializer = new JacksonJsonRedisSerializer<>(objectMapper, ProviderDTO.class);
        JacksonJsonRedisSerializer<BucketDTO> bucketDtoSerializer = new JacksonJsonRedisSerializer<>(objectMapper, BucketDTO.class);
        JacksonJsonRedisSerializer<ObjectPolicyDTO> objectPolicyDtoSerializer = new JacksonJsonRedisSerializer<>(objectMapper, ObjectPolicyDTO.class);

        // List serializers
        ListRedisSerializer<ProviderDTO> providerListSerializer = new ListRedisSerializer<>(objectMapper, new TypeReference<>() {});
        ListRedisSerializer<BucketDTO> bucketListSerializer = new ListRedisSerializer<>(objectMapper, new TypeReference<>() {});
        ListRedisSerializer<ObjectPolicyDTO> objectPolicyListSerializer = new ListRedisSerializer<>(objectMapper, new TypeReference<>() {});

        // Single object caches
        cacheConfigs.put("providerCache", RedisCacheConfiguration.defaultCacheConfig()
                .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(providerDtoSerializer))
                .entryTtl(Duration.ofMinutes(15)));

        cacheConfigs.put("bucketCache", RedisCacheConfiguration.defaultCacheConfig()
                .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(bucketDtoSerializer))
                .entryTtl(Duration.ofMinutes(15)));

        cacheConfigs.put("objectPolicyCache", RedisCacheConfiguration.defaultCacheConfig()
                .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(objectPolicyDtoSerializer))
                .entryTtl(Duration.ofMinutes(15)));

        // List caches
        cacheConfigs.put("providersCache", RedisCacheConfiguration.defaultCacheConfig()
                .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(providerListSerializer))
                .entryTtl(Duration.ofMinutes(15)));

        cacheConfigs.put("bucketsCache", RedisCacheConfiguration.defaultCacheConfig()
                .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(bucketListSerializer))
                .entryTtl(Duration.ofMinutes(15)));

        cacheConfigs.put("objectPoliciesCache", RedisCacheConfiguration.defaultCacheConfig()
                .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(objectPolicyListSerializer))
                .entryTtl(Duration.ofMinutes(15)));

        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(defaultCacheConfig)
                .withInitialCacheConfigurations(cacheConfigs)
                .transactionAware()
                .build();
    }

    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory, ObjectMapper objectMapper) {
        RedisTemplate<String, Object> redisTemplate = new RedisTemplate<>();
        redisTemplate.setConnectionFactory(factory);

        JacksonJsonRedisSerializer<Object> serializer =
                new JacksonJsonRedisSerializer<>(objectMapper, Object.class);

        redisTemplate.setKeySerializer(new StringRedisSerializer());
        redisTemplate.setValueSerializer(serializer);
        redisTemplate.setHashKeySerializer(new StringRedisSerializer());
        redisTemplate.setHashValueSerializer(serializer);

        return redisTemplate;
    }
}