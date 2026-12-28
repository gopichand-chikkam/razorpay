package com.googlerman.razorpay.merchant.cache;


import com.googlerman.razorpay.common.enums.Environment;

import java.time.LocalDateTime;
import java.util.UUID;

public record ApiKeyEntry(UUID id, String keyId, String keySecretHash, String previousKeySecretHash,
                          boolean enabled,
                          LocalDateTime gracePeriodExpiresAt, UUID merchantId, Environment environment) {

    public boolean isGracePeriodValid() {
        return gracePeriodExpiresAt != null && LocalDateTime.now().isAfter(gracePeriodExpiresAt);
    }
}
