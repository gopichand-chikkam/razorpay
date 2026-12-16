package com.googlerman.razorpay.payment.service.impl;

import com.googlerman.razorpay.common.enums.OrderStatus;
import com.googlerman.razorpay.common.enums.PaymentEvent;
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
import com.googlerman.razorpay.payment.stateMachine.PaymentTransitionLogService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentServiceImpl implements PaymentService {
    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentTransitionLogService paymentTransitionLogService;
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
                .idempotencyKey(orderRecord.getReceipt())
                .amount(orderRecord.getAmount())
                .paymentStatus(PaymentStatus.CREATED)
                .paymentMethod(request.method())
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
        paymentTransitionLogService.apply(payment,PaymentEvent.AUTHORIZE_ATTEMPT);
        PaymentResult paymentResult = paymentGateWayRouter.initiate(paymentAdapterRequest);

        switch (paymentResult) {
            case PaymentResult.Success success -> payment.setBankReference(success.bankReference());
            case PaymentResult.Pending pending -> payment.setProcessorReference(pending.registrationReference());
            case PaymentResult.Failure failure -> {
                // payment.setPaymentStatus(PaymentStatus.FAILED);
                PaymentStatus next = paymentTransitionLogService.apply(payment, PaymentEvent.AUTHORIZE_FAIL);
                payment.setErrorCode(failure.errorCode());
                payment.setErrorDescription(failure.errorDescription());
            }
        }
        payment = paymentRepository.save(payment);
        orderRecord = orderRepository.save(orderRecord);

        return paymentMapper.toResponse(payment);
    }

    @Override
    public PaymentResponse capture(UUID merchantId, UUID paymentId) {
        Payment payment = paymentRepository.findById(paymentId).orElseThrow(() -> new ResourceNotFoundException("Payment not exists with this id :" + paymentId));

        PaymentStatus next = paymentTransitionLogService.apply(payment, PaymentEvent.CAPTURE_REQUEST);
        PaymentResult paymentResult = paymentGateWayRouter.capture(payment.getPaymentMethod(), paymentId);

        if (paymentResult instanceof PaymentResult.Success success) {

            PaymentStatus nextStatus = paymentTransitionLogService.apply(payment, PaymentEvent.CAPTURE_SUCCESS);
            payment.setCapturedAt(LocalDateTime.now());
            log.info("Payment Captured, paymentId:{}", paymentId);
        } else if (paymentResult instanceof PaymentResult.Failure failure) {

            PaymentStatus nextStatus = paymentTransitionLogService.apply(payment, PaymentEvent.CAPTURE_FAIL);
            payment.setErrorCode(failure.errorCode());
            payment.setErrorDescription(failure.errorDescription());
            log.warn("Payment Captured Failed, paymentId:{}", paymentId);
        }

        payment = paymentRepository.save(payment);
        return paymentMapper.toResponse(payment);
    }

    @Override
    public void resolveAuthorization(UUID paymentId, boolean approve, String bankRef, String errorCode, String errorDescription) {
        Payment payment = paymentRepository.findById(paymentId).orElseThrow(() -> new ResourceNotFoundException("Payment is not exists with this Id:" + paymentId));
        OrderRecord orderRecord = payment.getOrder();
        if (approve) {

            paymentTransitionLogService.apply(payment, PaymentEvent.AUTHORIZE_SUCCESS);
            payment.setBankReference(bankRef);
            payment.setAuthorizedAt(LocalDateTime.now());

            paymentTransitionLogService.apply(payment, PaymentEvent.CAPTURE_REQUEST);
            PaymentResult captureResult = paymentGateWayRouter.capture(payment.getPaymentMethod(), paymentId);
            if (captureResult instanceof PaymentResult.Success success) {
                paymentTransitionLogService.apply(payment, PaymentEvent.CAPTURE_SUCCESS);
                orderRecord.setOrderStatus(OrderStatus.PAID);
            } else if (captureResult instanceof PaymentResult.Failure failure) {
                paymentTransitionLogService.apply(payment, PaymentEvent.CAPTURE_FAIL);
                payment.setErrorCode(failure.errorCode());
                payment.setErrorDescription(failure.errorDescription());
            }
        } else {
            paymentTransitionLogService.apply(payment, PaymentEvent.AUTHORIZE_FAIL);
            payment.setErrorCode(errorCode);
            payment.setErrorDescription(errorDescription);
        }

    }
}
