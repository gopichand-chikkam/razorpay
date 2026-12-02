package com.googlerman.razorpay.payment.gateway.dto;

import com.googlerman.razorpay.common.enums.PaymentMethod;

import java.util.Map;
import java.util.UUID;

public record PaymentAdapterRequest(UUID orderId, UUID merchantId, PaymentMethod paymentMethod,
                                    Map<String, Object> method) {
}
