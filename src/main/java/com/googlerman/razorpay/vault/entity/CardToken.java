package com.googlerman.razorpay.vault.entity;


import com.googlerman.razorpay.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Setter
@RequiredArgsConstructor
@AllArgsConstructor
@Builder
public class CardToken extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
     @Column(nullable = false,length = 50,unique = true)
    private String token;

     @ManyToOne(fetch = FetchType.LAZY,optional = false)
     @JoinColumn(name = "vault_card_id",nullable = false)
     private VaultCard vaultCard;

     private UUID customer_id;
     private UUID merchant_id;

     private LocalDateTime revokedAt;
}
