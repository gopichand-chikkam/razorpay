package com.googlerman.razorpay.vault.dto.request;

import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.LuhnCheck;

import java.util.UUID;

public record TokenizeRequest(
        @NotBlank(message = "Card number is required")
        @LuhnCheck(message = "Card number is invalid")
        @Pattern(regexp = "^[0,9]{13,19}$", message = "PAN length is invalid")
        String pan,

        @NotBlank(message = "expiry month is invalid")
        Integer expiryYear,

        @NotBlank(message = "expiry month is invalid")
        @Min(value = 1, message = "Month value range from 1 to 12")
        @Max(value = 12, message = "Month value range from 1 to 12")
        Integer expiryMonth,

        @NotBlank(message = "Invalid cvv details")
        @Pattern(regexp = "^[0,9]{3,4}$", message = "Cvv length is invalid")
        Integer cvv,

        String cardHolderName,


        UUID customerId) {
}
