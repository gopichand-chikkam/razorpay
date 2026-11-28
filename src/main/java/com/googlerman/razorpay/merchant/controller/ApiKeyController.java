package com.googlerman.razorpay.merchant.controller;

import com.googlerman.razorpay.merchant.dto.request.ApiKeyCreationRequest;
import com.googlerman.razorpay.merchant.dto.response.ApiKeyGenerateResponse;
import com.googlerman.razorpay.merchant.dto.response.ApiKeyResponse;
import com.googlerman.razorpay.merchant.entity.ApiKey;
import com.googlerman.razorpay.merchant.service.ApiKeyService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/merchants/{merchantId}/api-keys")
@RequiredArgsConstructor
public class ApiKeyController {
    private final ApiKeyService apiKeyService;


    @PostMapping
    public ResponseEntity<ApiKeyGenerateResponse>create(@PathVariable UUID merchantId, @RequestBody ApiKeyCreationRequest apiKeyCreationRequest){
        return ResponseEntity.ok(apiKeyService.createKey(merchantId,apiKeyCreationRequest));
    }


    @GetMapping
    public ResponseEntity<List<ApiKeyResponse>>getAllKeysOfMerchant(@PathVariable UUID merchantId){
        return ResponseEntity.ok(apiKeyService.getAllKeyOfMerchant(merchantId));
    }


    @DeleteMapping("/{apiKeyId}")
    public ResponseEntity<Void>invokeTheApiKey(@PathVariable UUID merchantId,@PathVariable UUID apiKeyId){
        apiKeyService.invokeApiKey(  merchantId,apiKeyId);
        return ResponseEntity.noContent().build();
    }
    @PostMapping("/{apiKeyId}/rotate")
    public ResponseEntity<ApiKeyGenerateResponse>rotateApiKey(@PathVariable UUID merchantId,@PathVariable UUID apiKeyId){
        return ResponseEntity.ok(apiKeyService.rotateApiKey(merchantId,apiKeyId));
    }
}
