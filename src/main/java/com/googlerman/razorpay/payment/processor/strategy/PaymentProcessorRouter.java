package com.googlerman.razorpay.payment.processor.strategy;


import com.googlerman.razorpay.common.enums.PaymentMethod;
import com.googlerman.razorpay.payment.processor.dto.PaymentProcessorRequest;
import com.googlerman.razorpay.payment.processor.dto.PaymentProcessorResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class PaymentProcessorRouter {

    final private Map<PaymentMethod, PaymentProcessor> paymentProcessorMapping;

    public PaymentProcessorResponse makePayment(PaymentProcessorRequest request) {
        PaymentProcessor paymentProcessor = paymentProcessorMapping.get(request.method());

        if (paymentProcessor == null) throw new IllegalArgumentException("paymentMethod Details are invalid");
        return paymentProcessor.charge(request);
    }
}
