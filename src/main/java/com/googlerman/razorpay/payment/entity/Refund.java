package com.googlerman.razorpay.payment.entity;

import com.googlerman.razorpay.common.entity.BaseEntity;
import com.googlerman.razorpay.common.entity.Money;
import com.googlerman.razorpay.common.enums.RefundStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.sql.SQLType;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Entity
@Getter
@Setter
@RequiredArgsConstructor
@AllArgsConstructor
@Builder
public class Refund extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "payment_id", nullable = false)
    private Payment payment;

    @Column(nullable = false)
    private UUID merchant_id;

    @Embedded
    private Money amount;

    @Enumerated(EnumType.STRING)
    private RefundStatus refundStatus = RefundStatus.PENDING;

    @Column(length = 100)
    private String bankReference;
    @Column(length = 100)
    private String errorCode;
    @Column(length = 200)
    private String errorDescription;


    @JdbcTypeCode(
            (SqlTypes.JSON)
    )
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> notes;

    private LocalDateTime processedAt;


}
