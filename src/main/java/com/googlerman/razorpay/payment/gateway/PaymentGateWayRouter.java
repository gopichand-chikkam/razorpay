package com.googlerman.razorpay.payment.gateway;

import com.googlerman.razorpay.common.enums.PaymentMethod;
import com.googlerman.razorpay.payment.config.PaymentAdapterConfig;
import com.googlerman.razorpay.payment.dto.response.PaymentResponse;
import com.googlerman.razorpay.payment.gateway.dto.PaymentAdapterRequest;
import com.googlerman.razorpay.payment.gateway.dto.PaymentResult;
import com.googlerman.razorpay.payment.gateway.paymentAdapters.PaymentAdapter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class PaymentGateWayRouter {
    private final Map<PaymentMethod, PaymentAdapter> paymentAdapters;

    public PaymentResult initiate(PaymentAdapterRequest paymentAdapterRequest) {

        PaymentAdapter paymentAdapter = paymentAdapters.get(paymentAdapterRequest.paymentMethod());
        return paymentAdapter.initiate(paymentAdapterRequest);
    }
}
