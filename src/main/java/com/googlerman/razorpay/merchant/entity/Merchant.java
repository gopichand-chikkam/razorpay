package com.googlerman.razorpay.merchant.entity;


import com.googlerman.razorpay.common.entity.BaseEntity;
import com.googlerman.razorpay.common.enums.BusinessType;
import com.googlerman.razorpay.common.enums.MerchantStatus;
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
@Table(name = "merchant")
public class Merchant extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 20)
    private String name;


    @Column(unique = true, nullable = false)
    private String email;
    @Column(length = 20)
    private String contact_number;
    @Column(length = 100)
    private String business_name;
    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private BusinessType business_type;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 200)
    private MerchantStatus status = MerchantStatus.PENDING_KYC;
    @Column(length = 200)
    private String website_url;
    @Column(length = 200)
    private String gst_id;
    @Column(length = 20)
    private String pan_id;
    @Column(length = 16)
    private String settlement_bank_account;
    @Column(length = 10)
    private String settlement_ifsc;
    @Column(length = 20)
    private String settlement_account_holder_name;
    private String created_by;
    private String updated_by;


}
