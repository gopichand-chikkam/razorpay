package com.googlerman.razorpay.payment.service;

import com.googlerman.razorpay.payment.dto.request.PaymentInitRequest;
import com.googlerman.razorpay.payment.dto.response.PaymentResponse;

import java.util.UUID;


public interface PaymentService {
    PaymentResponse initiatePayment(PaymentInitRequest request, UUID merchantId);

    PaymentResponse capture(UUID merchantId, UUID paymentId);

    void resolveAuthorization(UUID paymentId, boolean approve, String bankRef, String  errorCode, String errorDescription);
}
