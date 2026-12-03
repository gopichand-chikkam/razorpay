package com.googlerman.razorpay.payment.gateway.dto;

import com.googlerman.razorpay.common.entity.Money;
import com.googlerman.razorpay.common.enums.PaymentMethod;

import java.util.Map;
import java.util.UUID;

public record PaymentAdapterRequest(UUID orderId, UUID paymentId, UUID merchantID, Money amount, PaymentMethod paymentMethod,
                                    Map<String, Object> method) {
}
