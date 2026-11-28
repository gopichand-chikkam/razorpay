package com.googlerman.razorpay.payment.entity;

import com.googlerman.razorpay.common.entity.BaseEntity;
import com.googlerman.razorpay.common.entity.Money;
import com.googlerman.razorpay.common.enums.OrderStatus;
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
@Table(name = "order_record")
public class OrderRecord extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "merchant_id", nullable = false)
    private UUID merchantId;

    @Embedded
    private Money amount;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OrderStatus orderStatus;

    @Column(length = 100)
    private String receipt;

    @Column(nullable = false)
    @Builder.Default
    private Integer attempts = 0;

    @JdbcTypeCode(
            (SqlTypes.JSON)
    )
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> notes;

    @Column(nullable = false, length = 50)
    private LocalDateTime expiredAt;
    private String idempotencyKey;

    private String created_by;
    private String updated_by;


}
