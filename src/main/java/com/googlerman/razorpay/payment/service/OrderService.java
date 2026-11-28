package com.googlerman.razorpay.payment.service;

import com.googlerman.razorpay.payment.dto.request.OrderRequest;
import com.googlerman.razorpay.payment.dto.response.OrderResponse;
import com.googlerman.razorpay.payment.dto.response.PaymentResponse;
import jakarta.validation.Valid;

import java.util.List;
import java.util.UUID;

public interface OrderService {
    OrderResponse createOrder(@Valid OrderRequest orderRequest, UUID merchantId);
    OrderResponse getById(UUID merchantId,UUID orderId);
    OrderResponse cancel(UUID merchantId,UUID orderId);
    List<PaymentResponse> listPayments(UUID merchantId,UUID orderId);
}
