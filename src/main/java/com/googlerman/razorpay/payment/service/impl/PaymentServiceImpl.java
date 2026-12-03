package com.googlerman.razorpay.payment.service.impl;

import com.googlerman.razorpay.common.enums.OrderStatus;
import com.googlerman.razorpay.common.enums.PaymentStatus;
import com.googlerman.razorpay.common.exceptions.BusinessException;
import com.googlerman.razorpay.common.exceptions.ResourceNotFoundException;
import com.googlerman.razorpay.payment.dto.request.PaymentInitRequest;
import com.googlerman.razorpay.payment.dto.response.PaymentResponse;
import com.googlerman.razorpay.payment.entity.OrderRecord;
import com.googlerman.razorpay.payment.entity.Payment;
import com.googlerman.razorpay.payment.gateway.PaymentGateWayRouter;
import com.googlerman.razorpay.payment.gateway.dto.PaymentAdapterRequest;
import com.googlerman.razorpay.payment.gateway.dto.PaymentResult;
import com.googlerman.razorpay.payment.mapper.PaymentMapper;
import com.googlerman.razorpay.payment.repository.OrderRepository;
import com.googlerman.razorpay.payment.repository.PaymentRepository;
import com.googlerman.razorpay.payment.service.PaymentService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {
    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;

    private final PaymentGateWayRouter paymentGateWayRouter;
    private final PaymentMapper paymentMapper;

    @Override
    @Transactional
    public PaymentResponse initiatePayment(PaymentInitRequest request, UUID merchantId) {
        OrderRecord orderRecord = orderRepository.findById(request.orderId()).orElseThrow(
                () -> new ResourceNotFoundException("Order is Not found With id: " + request.orderId()));

        if (orderRecord.getOrderStatus() != OrderStatus.ATTEMPTED && orderRecord.getOrderStatus() != OrderStatus.CREATED) {
            throw new BusinessException("Order is not payable for status :" + orderRecord.getOrderStatus());
        }

        orderRecord.setOrderStatus(OrderStatus.ATTEMPTED);
        orderRecord.setAttempts(orderRecord.getAttempts() + 1);


        Payment payment = Payment.builder()
                .merchantId(merchantId)
                .order(orderRecord)
                .amount(orderRecord.getAmount())
                .paymentStatus(PaymentStatus.CREATED)
                .methodDetails(request.methodDetails())
                .build();

        payment = paymentRepository.save(payment);

        PaymentAdapterRequest paymentAdapterRequest = new PaymentAdapterRequest(
                orderRecord.getId(),
                payment.getId(),
                merchantId,
                payment.getAmount(),
                request.method(),
                request.methodDetails());

        PaymentResult paymentResult = paymentGateWayRouter.initiate(paymentAdapterRequest);

        switch (paymentResult) {
            case PaymentResult.Success success -> payment.setBankReference(success.bankReference());
            case PaymentResult.Pending pending -> payment.setProcessorReference(pending.registrationReference());
            case PaymentResult.Failure failure -> {
                payment.setPaymentStatus(PaymentStatus.FAILED);
                payment.setErrorCode(failure.errorCode());
                payment.setErrorDescription(failure.errorDescription());
            }
        }
        payment = paymentRepository.save(payment);
        orderRecord = orderRepository.save(orderRecord);

        return paymentMapper.toResponse(payment);

    }
}
