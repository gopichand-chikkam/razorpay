package com.googlerman.razorpay.merchant.controller;

import com.googlerman.razorpay.merchant.dto.request.LoginRequest;
import com.googlerman.razorpay.merchant.dto.request.MerchantSignUpRequest;
import com.googlerman.razorpay.merchant.dto.response.LoginResponse;
import com.googlerman.razorpay.merchant.dto.response.MerchantResponse;
import com.googlerman.razorpay.merchant.service.AuthService;
import com.googlerman.razorpay.payment.simulator.SimulatorConfig;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Slf4j
@RequestMapping("/v1/auth")
public class AuthController {
    private final AuthService authService;

    @PostMapping("/signup")
    public ResponseEntity<MerchantResponse>signUp(@RequestBody MerchantSignUpRequest request){
        return ResponseEntity.ok(authService.signUp(request));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse>signUp(@Valid @RequestBody LoginRequest request){
        return ResponseEntity.ok(authService.login(request));
    }

}
