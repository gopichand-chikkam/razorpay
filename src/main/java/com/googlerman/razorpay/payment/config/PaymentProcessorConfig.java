package com.googlerman.razorpay.payment.config;

import com.googlerman.razorpay.common.enums.PaymentMethod;
import com.googlerman.razorpay.payment.gateway.paymentAdapters.impl.UpiPaymentAdapter;
import com.googlerman.razorpay.payment.processor.strategy.PaymentProcessor;
import com.googlerman.razorpay.payment.processor.strategy.impl.CardPaymentProcessor;
import com.googlerman.razorpay.payment.processor.strategy.impl.NetBankingPaymentProcessor;
import com.googlerman.razorpay.payment.processor.strategy.impl.UpiPaymentProcessor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@RequiredArgsConstructor
@Configuration
public class PaymentProcessorConfig {

    private final CardPaymentProcessor cardPaymentProcessor;
    private final UpiPaymentProcessor upiPaymentProcessor;
    private final NetBankingPaymentProcessor netBankingPaymentProcessor;

    @Bean
    public Map<PaymentMethod, PaymentProcessor> paymentProcessorMap() {
        return Map.of(PaymentMethod.CARD, cardPaymentProcessor,
                PaymentMethod.UPI, upiPaymentProcessor,
                PaymentMethod.NET_BANKING, netBankingPaymentProcessor);
    }
}
