package com.googlerman.razorpay.merchant.cache;

import java.util.Optional;

public interface ApiKeyCache {

    Optional<ApiKeyEntry> get(String apiKey);
    void put(String apiKey, ApiKeyEntry apiKeyEntry);
    void evict(String apiKey);
}
