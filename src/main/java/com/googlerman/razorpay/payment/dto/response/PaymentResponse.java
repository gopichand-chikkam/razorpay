package com.googlerman.razorpay.payment.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.googlerman.razorpay.common.entity.Money;
import com.googlerman.razorpay.common.enums.PaymentMethod;
import com.googlerman.razorpay.common.enums.PaymentStatus;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
@JsonInclude(JsonInclude.Include.NON_NULL)
public record PaymentResponse(
        UUID id,
        UUID orderId,
        UUID merchantId,
        Money amount,
        PaymentStatus paymentStatus,
        PaymentMethod paymentMethod,
        Map<String, Object> methodDetails,
        String errorCode,
        String errorDescription,
        Long refundedAmountPaise,
        LocalDateTime capturedAt,
        LocalDateTime createdAt) {
}
