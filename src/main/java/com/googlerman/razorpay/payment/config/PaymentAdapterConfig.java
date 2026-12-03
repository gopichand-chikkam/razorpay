package com.googlerman.razorpay.payment.config;

import com.googlerman.razorpay.common.enums.PaymentMethod;
import com.googlerman.razorpay.payment.gateway.paymentAdapters.PaymentAdapter;
import com.googlerman.razorpay.payment.gateway.paymentAdapters.impl.CardPaymentAdapter;
import com.googlerman.razorpay.payment.gateway.paymentAdapters.impl.NetBankingPaymentAdapter;
import com.googlerman.razorpay.payment.gateway.paymentAdapters.impl.UpiPaymentAdapter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
@RequiredArgsConstructor
public class PaymentAdapterConfig {
    private final CardPaymentAdapter cardPaymentAdapter;
    private final UpiPaymentAdapter upiPaymentAdapter;
    private final NetBankingPaymentAdapter netBankingPaymentAdapter;

    @Bean
    public Map<PaymentMethod, PaymentAdapter> paymentAdapterMapping() {
        return Map.of(PaymentMethod.CARD, cardPaymentAdapter,
                PaymentMethod.UPI, upiPaymentAdapter,
                PaymentMethod.NET_BANKING, netBankingPaymentAdapter

        );
    }
}
