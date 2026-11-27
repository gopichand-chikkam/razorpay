package com.googlerman.razorpay.operations.entity;

import com.googlerman.razorpay.common.enums.WebHookEventStatus;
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
@RequiredArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "webhook_event")
public class WebHookEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID merchantId;
    @Column(nullable = false,length = 100)
    private String eventType;

    @JdbcTypeCode(
            (SqlTypes.JSON)
    )
    @Column(columnDefinition = "jsonb")
    private Map<String,Object> payLoad;
    @Column(nullable = false)
    private String targetUrl;
    @Column(nullable = false)
    private String signature;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WebHookEventStatus status;
    @Column(nullable = false)
    private Integer attempts=0;

    private LocalDateTime nextRetryAt;

    private LocalDateTime LastAttemptAt;
    private Integer lastResponseCode;
    @Column(length = 1000)
    private String lastResponseBody;
    private LocalDateTime deliveredAt;



}
