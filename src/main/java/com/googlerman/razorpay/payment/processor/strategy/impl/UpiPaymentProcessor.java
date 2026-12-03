package com.googlerman.razorpay.payment.processor.strategy.impl;

import com.googlerman.razorpay.common.utils.Randomizer;
import com.googlerman.razorpay.payment.processor.dto.PaymentProcessorRequest;
import com.googlerman.razorpay.payment.processor.dto.PaymentProcessorResponse;
import com.googlerman.razorpay.payment.processor.strategy.PaymentProcessor;
import org.springframework.stereotype.Component;

@Component
public class UpiPaymentProcessor implements PaymentProcessor {
    @Override
    public PaymentProcessorResponse charge(PaymentProcessorRequest paymentProcessorRequest) {

        final String VPA_CODE_FAIL = "fail@okaxis";

        String bankCode = paymentProcessorRequest.methodDetails() != null
                ? paymentProcessorRequest.methodDetails().get("VPA").toString()
                : null;

        if (VPA_CODE_FAIL.equals(bankCode)) {
            return new PaymentProcessorResponse.Failure(
                    "UPI REJECTED",
                    "Bank rejected a transaction registration");
        }

        String processorRef = "UPI_PROCESSOR" + Randomizer.getRandomSecretKey(16);

        String redirectRef = "BANK_REF" + processorRef;

        return new PaymentProcessorResponse.Success(processorRef, redirectRef);
    }
}
