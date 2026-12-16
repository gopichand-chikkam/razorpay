package com.googlerman.razorpay.merchant.service;

import com.googlerman.razorpay.merchant.dto.request.LoginRequest;
import com.googlerman.razorpay.merchant.dto.request.MerchantSignUpRequest;
import com.googlerman.razorpay.merchant.dto.response.LoginResponse;
import com.googlerman.razorpay.merchant.dto.response.MerchantResponse;
import jakarta.validation.Valid;

public interface AuthService {
    MerchantResponse signUp(MerchantSignUpRequest merchantSignUpRequest);

    LoginResponse login(LoginRequest request);
}
