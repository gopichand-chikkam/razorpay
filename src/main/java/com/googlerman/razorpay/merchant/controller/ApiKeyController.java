package com.googlerman.razorpay.merchant.controller;

import com.googlerman.razorpay.merchant.dto.request.ApiKeyCreationRequest;
import com.googlerman.razorpay.merchant.dto.response.ApiKeyGenerateResponse;
import com.googlerman.razorpay.merchant.dto.response.ApiKeyResponse;
import com.googlerman.razorpay.merchant.entity.ApiKey;
import com.googlerman.razorpay.merchant.security.MerchantContext;
import com.googlerman.razorpay.merchant.service.ApiKeyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/merchants/api-keys")
@RequiredArgsConstructor
@Slf4j
public class ApiKeyController {
    private final ApiKeyService apiKeyService;
    private final MerchantContext merchantContext;

    @PostMapping
    public ResponseEntity<ApiKeyGenerateResponse>create(@RequestBody ApiKeyCreationRequest apiKeyCreationRequest){
        log.info(merchantContext.getMerchantId()+"------------------");
        return ResponseEntity.ok(apiKeyService.createKey(merchantContext.getMerchantId(),apiKeyCreationRequest));
    }


    @GetMapping
    public ResponseEntity<List<ApiKeyResponse>>getAllKeysOfMerchant(){
        return ResponseEntity.ok(apiKeyService.getAllKeyOfMerchant(merchantContext.getMerchantId()));
    }


    @DeleteMapping("/{apiKeyId}")
    public ResponseEntity<Void>invokeTheApiKey(@PathVariable UUID merchantId,@PathVariable UUID apiKeyId){
        apiKeyService.invokeApiKey(  merchantContext.getMerchantId(),apiKeyId);
        return ResponseEntity.noContent().build();
    }
    @PostMapping("/{apiKeyId}/rotate")
    public ResponseEntity<ApiKeyGenerateResponse>rotateApiKey(@PathVariable UUID merchantId,@PathVariable UUID apiKeyId){
        return ResponseEntity.ok(apiKeyService.rotateApiKey(merchantContext.getMerchantId(),apiKeyId));
    }
}
