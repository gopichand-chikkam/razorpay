package com.googlerman.razorpay.payment.gateway.paymentAdapters.impl;

import com.googlerman.razorpay.payment.gateway.dto.PaymentAdapterRequest;
import com.googlerman.razorpay.payment.gateway.dto.PaymentResult;
import com.googlerman.razorpay.payment.gateway.paymentAdapters.PaymentAdapter;

import java.util.UUID;

public class WalletPaymentAdapter implements PaymentAdapter {

    @Override
    public PaymentResult initiate(PaymentAdapterRequest paymentAdapterRequest) {
           return null;
    }

    @Override
    public PaymentResult capture(UUID paymentID) {
        return null;
    }
}
