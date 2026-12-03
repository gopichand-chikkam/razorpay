package com.googlerman.razorpay.payment.processor.strategy.impl;

import com.googlerman.razorpay.payment.processor.dto.PaymentProcessorRequest;
import com.googlerman.razorpay.payment.processor.dto.PaymentProcessorResponse;
import com.googlerman.razorpay.payment.processor.strategy.PaymentProcessor;
import org.springframework.stereotype.Component;

@Component
public class CardPaymentProcessor implements PaymentProcessor {
    @Override
    public PaymentProcessorResponse charge(PaymentProcessorRequest paymentProcessorRequest) {

        //Todo implement CardPaymentProcessor
       // return new PaymentProcessorResponse.Pending();
        return null;
    }
}
