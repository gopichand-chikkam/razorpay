package com.googlerman.razorpay.merchant.cache;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.util.Optional;

@Component
@Slf4j
@RequiredArgsConstructor
public class ApiKeyCacheImpl implements ApiKeyCache {

    private final StringRedisTemplate redisTemplate;
    private final String API_KEY_PREFIX = "API_KEY_ID";

    private final ObjectMapper objectMapper;


    private final Duration TTL = Duration.ofMinutes(5);

    @Override
    public Optional<ApiKeyEntry> get(String apiKey) {

        try {
            String jsonApiKeyData = redisTemplate.opsForValue().get(API_KEY_PREFIX + apiKey);
            if (jsonApiKeyData != null) {
                log.info("fetched the apikey from cache {}:"+ jsonApiKeyData);
                return Optional.of(objectMapper.readValue(jsonApiKeyData, ApiKeyEntry.class));
            }

            log.warn("the cache Data is not available for the key : {}", apiKey);
            return Optional.empty();
        } catch (Exception e) {
            log.warn("the cache Data is not available for the key : {}", apiKey);
            log.warn(e.getMessage());
            return Optional.empty();
        }
    }

    @Override
    public void put(String apiKey, ApiKeyEntry apiKeyEntry) {
        try {
            redisTemplate.opsForValue().set(API_KEY_PREFIX + apiKey,
                    objectMapper.writeValueAsString(apiKeyEntry),
                    TTL);
        } catch (Exception e) {
            log.warn("unable to put the cache date in redis : {}", apiKey);
        }
    }

    @Override
    public void evict(String apiKey) {
        try {
            redisTemplate.delete(API_KEY_PREFIX + apiKey);
        } catch (Exception e) {
            log.warn("unable to delete the data {}", apiKey);
        }
    }
}
