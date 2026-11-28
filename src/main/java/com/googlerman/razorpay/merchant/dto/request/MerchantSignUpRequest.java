package com.googlerman.razorpay.merchant.dto.request;

import com.googlerman.razorpay.common.enums.BusinessType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.NonNull;


public record MerchantSignUpRequest(
        @NotNull(message = "name is Required")
        String name,
        @NotNull(message = "email is required")
        @Email(message = "give correct Email")
        String email,

        @NotNull(message = "PassWord is required")
        String password,
        String businessName,
        BusinessType businessType) {


}
