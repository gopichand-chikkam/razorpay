package com.googlerman.razorpay.payment.gateway.paymentAdapters;

import com.googlerman.razorpay.payment.entity.Payment;
import com.googlerman.razorpay.payment.gateway.dto.PaymentAdapterRequest;
import com.googlerman.razorpay.payment.gateway.dto.PaymentResult;

import java.util.UUID;

public interface PaymentAdapter {
     PaymentResult initiate(PaymentAdapterRequest paymentAdapterRequest);
     PaymentResult capture(UUID paymentID);
}
