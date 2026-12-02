package com.googlerman.razorpay.payment.processor.strategy;

import com.googlerman.razorpay.payment.processor.dto.PaymentProcessorRequest;
import com.googlerman.razorpay.payment.processor.dto.PaymentProcessorResponse;

public interface PaymentProcessor {
     PaymentProcessorResponse charge(PaymentProcessorRequest paymentProcessorRequest);
}
