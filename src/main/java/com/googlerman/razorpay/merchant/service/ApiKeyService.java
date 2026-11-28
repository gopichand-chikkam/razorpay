package com.googlerman.razorpay.merchant.service;

import com.googlerman.razorpay.merchant.dto.request.ApiKeyCreationRequest;
import com.googlerman.razorpay.merchant.dto.response.ApiKeyGenerateResponse;
import com.googlerman.razorpay.merchant.dto.response.ApiKeyResponse;

import java.util.List;
import java.util.UUID;


public interface ApiKeyService {
    ApiKeyGenerateResponse createKey(UUID merchantId, ApiKeyCreationRequest apiKeyCreationRequest);

    List<ApiKeyResponse> getAllKeyOfMerchant(UUID merchantId);

    void invokeApiKey(UUID merchantId, UUID apiKeyId);

    ApiKeyGenerateResponse rotateApiKey(UUID merchantId, UUID apiKeyId);
}
