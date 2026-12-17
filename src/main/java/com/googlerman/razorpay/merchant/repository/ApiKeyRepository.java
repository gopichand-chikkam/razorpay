package com.googlerman.razorpay.merchant.repository;

import com.googlerman.razorpay.merchant.dto.response.ApiKeyGenerateResponse;
import com.googlerman.razorpay.merchant.entity.ApiKey;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ApiKeyRepository extends JpaRepository<ApiKey, UUID> {
    List<ApiKey> findAllByMerchant_Id(UUID merchantId);


    Optional<ApiKey> findByKeyId(String keyId);
}
