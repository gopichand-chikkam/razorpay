package com.googlerman.razorpay.merchant.entity;

import com.googlerman.razorpay.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Getter
@Setter
@AllArgsConstructor
@RequiredArgsConstructor
@Builder
@Table(name = "merchant_webhook_config")
public class MerchantWebhookConfig extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "merchant_id",nullable = false)
    private Merchant merchant;

    @Column(nullable = false)
     private boolean enabled=true;
    private String targetUrl;
    @Column(length = 255)
    private String eventTypes;
    @Column(length = 255)
    private String webhookSecretHash;
}
