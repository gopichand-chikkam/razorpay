package com.googlerman.razorpay.payment.config;

import com.googlerman.razorpay.common.enums.PaymentMethod;
import com.googlerman.razorpay.payment.processor.strategy.PaymentProcessor;
import com.googlerman.razorpay.payment.processor.strategy.impl.CardPaymentProcessor;
import com.googlerman.razorpay.payment.processor.strategy.impl.NetBankingPaymentProcessor;
import com.googlerman.razorpay.payment.processor.strategy.impl.UpiPaymentProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
public class PaymentProcessorConfig {

    @Bean
    public Map<PaymentMethod, PaymentProcessor> paymentProcessorMap() {
        return Map.of(PaymentMethod.CARD, new CardPaymentProcessor(),
                PaymentMethod.UPI, new UpiPaymentProcessor(),
                PaymentMethod.NET_BANKING, new NetBankingPaymentProcessor());
    }
}
