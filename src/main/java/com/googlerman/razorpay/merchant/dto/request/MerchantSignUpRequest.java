package com.googlerman.razorpay.merchant.dto.request;

import com.googlerman.razorpay.common.enums.BusinessType;
import lombok.NonNull;


public record MerchantSignUpRequest(

        String name,

        String email,
        String password,
        String businessName,
        BusinessType businessType) {



}
