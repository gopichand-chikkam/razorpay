package com.googlerman.razorpay.payment.entity;

import com.googlerman.razorpay.common.entity.BaseEntity;
import com.googlerman.razorpay.common.enums.PaymentEvent;
import com.googlerman.razorpay.common.enums.PaymentStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Setter
@AllArgsConstructor
@RequiredArgsConstructor
@Builder
@Table(name = "payment_transition_log")
public class PaymentTransitionLog extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;


    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "payment_id", nullable = false)
    private Payment payment;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private PaymentStatus fromStatus;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private PaymentStatus toStatus;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private PaymentEvent paymentEvent;

    @Column(length = 100)
    private String actor;

    @Column(nullable = false)
    private LocalDateTime occurredAt;


}
