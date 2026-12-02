package com.googlerman.razorpay.payment.processor.dto;

import com.googlerman.razorpay.common.entity.Money;
import com.googlerman.razorpay.common.enums.PaymentMethod;

import java.util.Map;

public record PaymentProcessorRequest(PaymentMethod method, Money amount, Map<String,Object> methodDetails) {
}
