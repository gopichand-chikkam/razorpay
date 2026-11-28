package com.googlerman.razorpay.payment.service.impl;

import com.googlerman.razorpay.common.enums.OrderStatus;
import com.googlerman.razorpay.common.exceptions.BusinessException;
import com.googlerman.razorpay.common.exceptions.DuplicateFoundException;
import com.googlerman.razorpay.common.exceptions.ResourceNotFoundException;
import com.googlerman.razorpay.payment.dto.request.OrderRequest;
import com.googlerman.razorpay.payment.dto.response.OrderResponse;
import com.googlerman.razorpay.payment.dto.response.PaymentResponse;
import com.googlerman.razorpay.payment.entity.OrderRecord;
import com.googlerman.razorpay.payment.entity.Payment;
import com.googlerman.razorpay.payment.mapper.PaymentMapper;
import com.googlerman.razorpay.payment.repository.OrderRepository;
import com.googlerman.razorpay.payment.repository.PaymentRepository;
import com.googlerman.razorpay.payment.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentMapper paymentMapper;
    @Value("${payment.order.default-order-expiry-minutes:30}")
    private int defaultOrderExpiryMinutes;

    @Override
    public OrderResponse createOrder(OrderRequest orderRequest, UUID merchantId) {
        OrderRecord orderRecord1 = orderRepository.findByMerchantIdAndReceipt(merchantId, orderRequest.receipt());
        if (orderRequest.receipt() != null && orderRepository.findByMerchantIdAndReceipt(merchantId, orderRequest.receipt()) != null) {
            throw new DuplicateFoundException("DUPLICATE_ORDER_REQUEST", "for this recept id the order is already exists");
        }

        OrderRecord orderRecord = OrderRecord.builder()
                .amount(orderRequest.amount())
                .merchantId(merchantId)
                .receipt(orderRequest.receipt())
                .notes(orderRequest.notes())
                .orderStatus(OrderStatus.CREATED)
                .expiredAt(orderRequest.expirationAt() != null ? orderRequest.expirationAt() : LocalDateTime.now().plusMinutes(defaultOrderExpiryMinutes))
                .build();
        orderRecord = orderRepository.save(orderRecord);
        return new OrderResponse(orderRecord.getId(), merchantId, orderRecord.getReceipt(), orderRecord.getAmount(), orderRecord.getNotes(), orderRecord.getOrderStatus(), orderRecord.getAttempts(), orderRecord.getExpiredAt(), null);
    }

    @Override
    public OrderResponse getById(UUID merchantId, UUID orderId) {
        OrderRecord orderRecord = orderRepository.findByIdAndMerchantId(orderId, merchantId).orElseThrow(() -> new ResourceNotFoundException("Order not found for this orderId" + orderId));
        return new OrderResponse(
                orderRecord.getId(),
                merchantId,
                orderRecord.getReceipt(),
                orderRecord.getAmount(),
                orderRecord.getNotes(), orderRecord.getOrderStatus(),
                orderRecord.getAttempts(), orderRecord.getExpiredAt(),
                null);
    }

    @Override
    public OrderResponse cancel(UUID merchantId, UUID orderId) {
        OrderRecord orderRecord = orderRepository.findByIdAndMerchantId(orderId, merchantId).orElseThrow(
                () -> new ResourceNotFoundException("Order not found for this orderId" + orderId));
        if (orderRecord.getOrderStatus() == OrderStatus.CANCELLED || orderRecord.getOrderStatus() == OrderStatus.PAID) {
            throw new BusinessException("Order Cannot be cancelled with order status:" + orderRecord.getOrderStatus());
        }
        orderRecord.setOrderStatus(OrderStatus.CANCELLED);
        orderRepository.save(orderRecord);
        return new OrderResponse(
                orderRecord.getId(),
                merchantId,
                orderRecord.getReceipt(),
                orderRecord.getAmount(),
                orderRecord.getNotes(), orderRecord.getOrderStatus(),
                orderRecord.getAttempts(), orderRecord.getExpiredAt(),
                null);

    }

    @Override
    public List<PaymentResponse> listPayments(UUID merchantId, UUID orderId) {
        OrderRecord orderRecord = orderRepository.findByIdAndMerchantId(orderId, merchantId).orElseThrow(
                () -> new ResourceNotFoundException("Order not found for this orderId" + orderId));
        List<Payment> orderPayments = paymentRepository.findByOrderId(orderId);
//        return orderPayments.stream().map(
//                payment -> paymentMapper.toResponse(payment)
//        ).collect(Collectors.toList());
        return paymentMapper.toResponse(orderPayments);
    }
}
