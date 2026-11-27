package com.googlerman.razorpay.merchant.service;

import com.googlerman.razorpay.merchant.dto.request.MerchantSignUpRequest;
import com.googlerman.razorpay.merchant.dto.response.MerchantResponse;

public interface AuthService {
    MerchantResponse signUp(MerchantSignUpRequest merchantSignUpRequest);
}
