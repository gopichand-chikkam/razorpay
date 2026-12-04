package com.googlerman.razorpay.payment.gateway.paymentAdapters.impl;

import com.googlerman.razorpay.common.exceptions.ResourceNotFoundException;
import com.googlerman.razorpay.payment.entity.OrderRecord;
import com.googlerman.razorpay.payment.gateway.dto.PaymentAdapterRequest;
import com.googlerman.razorpay.payment.gateway.dto.PaymentResult;
import com.googlerman.razorpay.payment.gateway.paymentAdapters.PaymentAdapter;
import com.googlerman.razorpay.payment.processor.dto.PaymentProcessorRequest;
import com.googlerman.razorpay.payment.processor.dto.PaymentProcessorResponse;
import com.googlerman.razorpay.payment.processor.strategy.PaymentProcessor;
import com.googlerman.razorpay.payment.processor.strategy.PaymentProcessorRouter;
import com.googlerman.razorpay.payment.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class CardPaymentAdapter implements PaymentAdapter {


    @Override
    public PaymentResult initiate(PaymentAdapterRequest paymentAdapterRequest) {
       return null;



    }

    @Override
    public PaymentResult capture(UUID paymentID) {
        return null;
    }
}
