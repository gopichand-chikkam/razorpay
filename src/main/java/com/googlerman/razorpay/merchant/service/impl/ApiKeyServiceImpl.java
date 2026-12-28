package com.googlerman.razorpay.merchant.service.impl;

import com.googlerman.razorpay.common.exceptions.ResourceNotFoundException;
import com.googlerman.razorpay.common.utils.Randomizer;
import com.googlerman.razorpay.merchant.cache.ApiKeyCache;
import com.googlerman.razorpay.merchant.dto.request.ApiKeyCreationRequest;
import com.googlerman.razorpay.merchant.dto.response.ApiKeyGenerateResponse;
import com.googlerman.razorpay.merchant.dto.response.ApiKeyResponse;
import com.googlerman.razorpay.merchant.entity.ApiKey;
import com.googlerman.razorpay.merchant.entity.Merchant;
import com.googlerman.razorpay.merchant.repository.ApiKeyRepository;
import com.googlerman.razorpay.merchant.repository.MerchantRepository;
import com.googlerman.razorpay.merchant.service.ApiKeyService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ApiKeyServiceImpl implements ApiKeyService {
    private final MerchantRepository merchantRepository;
    private final ApiKeyRepository apiKeyRepository;
    private final BCryptPasswordEncoder bcrypt= new BCryptPasswordEncoder();
    private final ApiKeyCache apiKeyCache;

    @Override
    @Transactional
    public ApiKeyGenerateResponse createKey(UUID merchantId, ApiKeyCreationRequest apiKeyCreationRequest) {

        Merchant merchant = merchantRepository.findById(merchantId).orElseThrow(() -> new ResourceNotFoundException("Merchant With is UUID is not exists"));
        String keyId = "rzr_" + apiKeyCreationRequest.environment().toString().toLowerCase() + Randomizer.getRandomSecretKey(24);
        String secretKey = Randomizer.getRandomSecretKey(32);
        ApiKey apiKey = ApiKey.builder()
                .keySecretHash(bcrypt.encode(secretKey))
                .keyId(keyId)
                .merchant(merchant)
                .environment(apiKeyCreationRequest.environment())
                .build();
        apiKey = apiKeyRepository.save(apiKey);

        return new ApiKeyGenerateResponse(merchantId, apiKey.getKeyId(), secretKey, apiKey.getEnvironment());
    }

    @Override
    public List<ApiKeyResponse> getAllKeyOfMerchant(UUID merchantId) {
        if (!merchantRepository.existsById(merchantId))
            throw new ResourceNotFoundException("Merchant With is UUID is not exists");

        return apiKeyRepository.findAllByMerchant_Id(merchantId).stream().map(
                apiKey ->
                        new ApiKeyResponse(apiKey.getId(), apiKey.getKeyId(), apiKey.getEnvironment(),
                                apiKey.isEnabled(), null, apiKey.getCreatedAt())).toList();
    }

    @Override
    @Transactional
    public void invokeApiKey(UUID merchantId, UUID apiKeyId) {
        ApiKey apiKey = apiKeyRepository.findById(apiKeyId)
                .filter(k ->
                        k.getMerchant().getId().equals(merchantId)
                ).orElseThrow(() -> new ResourceNotFoundException("enter valid apiKeyDetails"));
        apiKey.setEnabled(false);
        apiKeyRepository.save(apiKey);
        apiKeyCache.evict(apiKey.getKeyId());
    }

    @Override
    @Transactional
    public ApiKeyGenerateResponse rotateApiKey(UUID merchantId, UUID apiKeyId) {
        ApiKey apiKey = apiKeyRepository.findById(apiKeyId)
                .filter(k ->
                        k.getMerchant().getId().equals(merchantId)
                ).orElseThrow(() -> new ResourceNotFoundException("enter valid apiKeyDetails"));

        String newSecretHashKey = Randomizer.getRandomSecretKey(32);

        apiKey.setPreviousKeySecretHash(apiKey.getKeySecretHash());
        apiKey.setKeySecretHash(bcrypt.encode(newSecretHashKey));
        apiKey.setGracePeriodExpiresAt(LocalDateTime.now().plusHours(24));
        apiKey.setRotatedAt(LocalDateTime.now());

        apiKey = apiKeyRepository.save(apiKey);
        apiKeyCache.evict(apiKey.getKeyId());
        return new ApiKeyGenerateResponse(apiKey.getMerchant().getId(), apiKey.getKeyId(), apiKey.getKeySecretHash(), apiKey.getEnvironment());
    }
}
