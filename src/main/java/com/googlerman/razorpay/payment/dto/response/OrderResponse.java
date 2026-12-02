package com.googlerman.razorpay.payment.dto.response;

import com.googlerman.razorpay.common.entity.Money;
import com.googlerman.razorpay.common.enums.OrderStatus;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public record OrderResponse(UUID orderId, UUID merchantId, String recept, Money amount,    Map<String, Object> notes,
                            OrderStatus orderStatus, Integer attempts, LocalDateTime expiresAt,
                            LocalDateTime createdAt) {
}
