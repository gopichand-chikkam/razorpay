package com.googlerman.razorpay.payment.processor.strategy.impl;

import com.googlerman.razorpay.common.utils.Randomizer;
import com.googlerman.razorpay.payment.processor.dto.PaymentProcessorRequest;
import com.googlerman.razorpay.payment.processor.dto.PaymentProcessorResponse;
import com.googlerman.razorpay.payment.processor.strategy.PaymentProcessor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class NetBankingPaymentProcessor implements PaymentProcessor {


    @Override
    public PaymentProcessorResponse charge(PaymentProcessorRequest paymentProcessorRequest) {


        final String BANK_CODE_FAIL = "BANK_CODE_FAIL";

        String bankCode = paymentProcessorRequest.methodDetails() != null
                ? paymentProcessorRequest.methodDetails().get("BANK").toString()
                : null;

        if (BANK_CODE_FAIL.equals(bankCode)) {
            return new PaymentProcessorResponse.Failure(
                    "BANK REJECTED",
                    "Bank rejected a transaction registration");
        }

        String processorRef = "NBK_PROCESSOR" + Randomizer.getRandomSecretKey(16);

        String redirectRef = "http://REDIRECT_BANK.com/" + processorRef;

        return new PaymentProcessorResponse.Success(processorRef, redirectRef);
    }
}
