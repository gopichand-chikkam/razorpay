package com.googlerman.razorpay.payment.entity;


import com.googlerman.razorpay.common.entity.BaseEntity;
import com.googlerman.razorpay.common.entity.Money;
import com.googlerman.razorpay.common.enums.PaymentMethod;
import com.googlerman.razorpay.common.enums.PaymentStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Entity
@Getter
@Setter
@AllArgsConstructor
@RequiredArgsConstructor
@Builder
@Table(name = "payment")
public class Payment extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id")
    private OrderRecord order;

    @Column(nullable = false)
    private UUID merchantId;
    @Embedded
    private Money amount;

    @Column(nullable = false, length = 100)
    private String idempotencyKey;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private PaymentStatus paymentStatus;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private PaymentMethod paymentMethod;

    @JdbcTypeCode(
            (SqlTypes.JSON)
    )
    @Column(columnDefinition = "jsonb", name = "method_details")
    private Map<String, Object> methodDetails;

    @Column(length = 100)
    private String bankReference;

    @Column(length = 100)
    private String processorReference;

    @Column(length = 100)
    private String errorCode;
    @Column(length = 100)
    private String errorDescription;


    private LocalDateTime authorizedAt;

    private LocalDateTime capturedAt;
    private LocalDateTime failedAt;
}
