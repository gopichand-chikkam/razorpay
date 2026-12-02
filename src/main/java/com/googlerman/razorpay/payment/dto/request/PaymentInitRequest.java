package com.googlerman.razorpay.payment.dto.request;

import com.googlerman.razorpay.common.enums.PaymentMethod;
import jakarta.validation.constraints.NotNull;

import java.util.Map;
import java.util.UUID;

public record PaymentInitRequest(@NotNull(message = "orderId is required") UUID orderId,
                                 @NotNull(message = "Payment Method is required") PaymentMethod method,
                                 Map<String, Object> methodDetails
) {
}
