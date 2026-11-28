package com.googlerman.razorpay.payment.dto.request;

import com.googlerman.razorpay.common.entity.Money;
import jakarta.validation.constraints.NotNull;
import org.jspecify.annotations.NonNull;

import java.time.LocalDateTime;
import java.util.HashMap;

public record OrderRequest(@NotNull(message = "amount is required")
                           Money amount,
                           String recept,
                           HashMap<String, Object> notes,
                           LocalDateTime expirationAt) {
}
