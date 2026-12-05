package com.googlerman.razorpay.vault.dto.response;

import com.googlerman.razorpay.common.enums.CardBrand;

public record TokenResponse(String token, String lastFour, CardBrand cardBrand, Integer expiryMonth,
                            Integer expiryYear) {
}
