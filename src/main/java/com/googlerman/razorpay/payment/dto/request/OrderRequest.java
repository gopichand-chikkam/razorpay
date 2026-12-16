package com.googlerman.razorpay.payment.dto.request;

import com.googlerman.razorpay.common.entity.Money;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public record OrderRequest(
//        UUID merchantId,
        @NotNull(message = "amount is required")
                           Money amount,
                           String receipt,
                           Map<String, Object> notes,
                           LocalDateTime expirationAt) {
}
