package com.googlerman.razorpay.payment.stateMachine;

import com.googlerman.razorpay.common.enums.PaymentEvent;
import com.googlerman.razorpay.common.enums.PaymentStatus;
import com.googlerman.razorpay.payment.entity.Payment;
import com.googlerman.razorpay.payment.entity.PaymentTransitionLog;
import com.googlerman.razorpay.payment.repository.PaymentRepository;
import com.googlerman.razorpay.payment.repository.PaymentTransitionLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PaymentTransitionLogService {
    private final PaymentTransitionLogRepository paymentTransitionLogRepository;
    private final PaymentStateMachine paymentStateMachine;
    private final PaymentRepository paymentRepository;

    public PaymentStatus apply(Payment payment, PaymentEvent paymentEvent) {

        PaymentStatus next = paymentStateMachine.transistion(payment.getPaymentStatus(), paymentEvent);



        PaymentTransitionLog paymentTransitionLog = PaymentTransitionLog.builder()
                .payment(payment)
                .fromStatus(payment.getPaymentStatus())
                .paymentEvent(paymentEvent)
                .toStatus(next)
                .actor("SYSTEM")
                .occurredAt(LocalDateTime.now())
                .build();
        payment.setPaymentStatus(next);
        payment.setUpdatedAt(LocalDateTime.now());
        paymentRepository.save(payment);
        paymentTransitionLogRepository.save(paymentTransitionLog);

        return next;
    }

}
