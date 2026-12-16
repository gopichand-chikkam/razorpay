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
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class PaymentGateWayRouter {
    private final Map<PaymentMethod, PaymentAdapter> paymentAdapters;

    public PaymentResult initiate(PaymentAdapterRequest paymentAdapterRequest) {

        PaymentAdapter paymentAdapter = paymentAdapters.get(paymentAdapterRequest.paymentMethod());
        if (paymentAdapter == null) {
            throw new IllegalArgumentException("No payment adapter registered for paymentMethod" + paymentAdapterRequest.method());
        }
        return paymentAdapter.initiate(paymentAdapterRequest);
    }

    public PaymentResult capture(PaymentMethod paymentMethod, UUID paymentId) {
        PaymentAdapter paymentAdapter = paymentAdapters.get(paymentMethod);
        if (paymentAdapter == null) {
            throw new IllegalArgumentException("No payment adapter registered for paymentMethod" + paymentMethod);
        }
        return paymentAdapter.capture(paymentId);
    }
}
