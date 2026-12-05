package com.googlerman.razorpay.payment.processor.strategy.impl;

import com.googlerman.razorpay.common.utils.Randomizer;
import com.googlerman.razorpay.payment.processor.dto.PaymentProcessorRequest;
import com.googlerman.razorpay.payment.processor.dto.PaymentProcessorResponse;
import com.googlerman.razorpay.payment.processor.strategy.PaymentProcessor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@Slf4j
public class CardPaymentProcessor implements PaymentProcessor {

    public static final String PAN_CARD_DECLINED = "4000000000002";
    public static final String PAN_CARD_EXPIRED = "4000000000002";

    @Override
    public PaymentProcessorResponse charge(PaymentProcessorRequest paymentProcessorRequest) {

        String pan = paymentProcessorRequest.pan();
        if (PAN_CARD_DECLINED.equals(pan)) {
            log.warn("Card declined");
            return new PaymentProcessorResponse.Failure("CARD_DECLINED", "Card declined by bank");

        }
        if (PAN_CARD_EXPIRED.equals(pan)) {
            log.info("Card has expired");
            return new PaymentProcessorResponse.Failure("CARD_EXPIRED", "Card has been expired");
        }
        String processorRef = "pro_REF" + Randomizer.getRandomSecretKey(10);

        return new PaymentProcessorResponse.Pending(processorRef);
    }
}
