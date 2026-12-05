package com.googlerman.razorpay.vault.controller;

import com.googlerman.razorpay.vault.dto.request.TokenizeRequest;
import com.googlerman.razorpay.vault.dto.response.TokenResponse;
import com.googlerman.razorpay.vault.service.VaultCardService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/vault")
public class VaultController {
     private final VaultCardService vaultCardService;
     private final UUID merchantId= UUID.randomUUID();


    @PostMapping("/tokenize")
    public ResponseEntity<TokenResponse> tokenize(@Valid @RequestBody TokenizeRequest tokenizeRequest){
        return ResponseEntity.ok(vaultCardService.tokenize(tokenizeRequest,merchantId));
    }


}
