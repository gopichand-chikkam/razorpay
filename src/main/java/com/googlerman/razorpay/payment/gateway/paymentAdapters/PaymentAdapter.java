package com.googlerman.razorpay.payment.gateway.paymentAdapters;

import com.googlerman.razorpay.payment.gateway.dto.PaymentAdapterRequest;
import com.googlerman.razorpay.payment.gateway.dto.PaymentResult;

public interface PaymentAdapter {
     PaymentResult initiate(PaymentAdapterRequest paymentAdapterRequest);
}
