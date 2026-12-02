package com.googlerman.razorpay.payment.config;

import com.googlerman.razorpay.common.enums.PaymentMethod;
import com.googlerman.razorpay.payment.gateway.paymentAdapters.PaymentAdapter;
import com.googlerman.razorpay.payment.gateway.paymentAdapters.impl.CardPaymentAdapter;
import com.googlerman.razorpay.payment.gateway.paymentAdapters.impl.NetBankingPaymentAdapter;
import com.googlerman.razorpay.payment.gateway.paymentAdapters.impl.UpiPaymentAdapter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
public class PaymentAdapterConfig {

    @Bean
    public Map<PaymentMethod, PaymentAdapter> paymentAdapterMapping() {
        return Map.of(PaymentMethod.CARD, new CardPaymentAdapter(),
                PaymentMethod.UPI, new UpiPaymentAdapter(),
                PaymentMethod.NET_BANKING, new NetBankingPaymentAdapter()

        );
    }
}
