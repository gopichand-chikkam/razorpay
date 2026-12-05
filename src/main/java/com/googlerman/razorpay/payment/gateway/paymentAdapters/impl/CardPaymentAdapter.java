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
import com.googlerman.razorpay.vault.service.VaultCardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class CardPaymentAdapter implements PaymentAdapter {
    private final VaultCardService vaultCardService;

    @Override
    public PaymentResult initiate(PaymentAdapterRequest paymentAdapterRequest) {

        String token = paymentAdapterRequest.method().get("Token").toString();
        PaymentProcessorResponse paymentProcessorResponse = vaultCardService.charge(
                paymentAdapterRequest.paymentId(),
                token,
                paymentAdapterRequest.amount(),
                paymentAdapterRequest.method());

        return switch (paymentProcessorResponse) {
            case PaymentProcessorResponse.Success success -> new PaymentResult.Success(success.bankReference());
            case PaymentProcessorResponse.Pending pending -> new PaymentResult.Pending(pending.registrationReference());
            case PaymentProcessorResponse.Failure failure ->
                    new PaymentResult.Failure(failure.errorCode(), failure.errorDescription());
        };


    }

    @Override
    public PaymentResult capture(UUID paymentID) {
        return null;
    }
}
