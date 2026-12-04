package com.googlerman.razorpay.payment.gateway.paymentAdapters.impl;

import com.googlerman.razorpay.common.enums.PaymentMethod;
import com.googlerman.razorpay.payment.gateway.dto.PaymentAdapterRequest;
import com.googlerman.razorpay.payment.gateway.dto.PaymentResult;
import com.googlerman.razorpay.payment.gateway.paymentAdapters.PaymentAdapter;
import com.googlerman.razorpay.payment.processor.dto.PaymentProcessorRequest;
import com.googlerman.razorpay.payment.processor.dto.PaymentProcessorResponse;
import com.googlerman.razorpay.payment.processor.strategy.PaymentProcessorRouter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@Slf4j
@RequiredArgsConstructor
public class NetBankingPaymentAdapter implements PaymentAdapter {
    private final PaymentProcessorRouter paymentProcessorRouter;

    @Override
    public PaymentResult initiate(PaymentAdapterRequest paymentAdapterRequest) {
        log.info("Initiate Payment with NetBanking ");
        try {


            PaymentProcessorRequest paymentProcessorRequest = PaymentProcessorRequest.
                    nonCard(paymentAdapterRequest.paymentId(),
                            PaymentMethod.NET_BANKING,
                            paymentAdapterRequest.amount(),
                            paymentAdapterRequest.method());

            PaymentProcessorResponse paymentProcessorResponse =
                    paymentProcessorRouter.charge(paymentProcessorRequest);

            switch (paymentProcessorResponse) {
                case PaymentProcessorResponse.Failure failure -> {
                    return new PaymentResult.Failure(failure.errorCode(), failure.errorDescription());
                }
                case PaymentProcessorResponse.Pending pending -> {
                    return new PaymentResult.Pending(pending.registrationReference());
                }
                case PaymentProcessorResponse.Success success -> {
                    return new PaymentResult.Success(success.bankReference());
                }

            }
        } catch (Exception e) {
            log.info("NetBanking failed, paymentId:{}", paymentAdapterRequest.paymentId());
            return new PaymentResult.Failure("NetBanking Failed",e.getMessage());
        }

    }

    @Override
    public PaymentResult capture(UUID paymentID) {
        return new PaymentResult.Success("NBK_REF");
    }
}
