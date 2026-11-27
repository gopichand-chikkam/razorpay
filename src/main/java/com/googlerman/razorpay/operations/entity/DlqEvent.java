package com.googlerman.razorpay.operations.entity;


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

public class DlqEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID merchantId;
    @Column(length = 1000)
    private String finalError;
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "web_hook_event_id")
    private WebHookEvent webHookEvent;
    @JdbcTypeCode(
            (SqlTypes.JSON)
    )
    @Column(columnDefinition = "jsonb",nullable = false)
    private Map<String,Object> payLoad;

    private LocalDateTime movedAt;

    private LocalDateTime replayedAt;

}
