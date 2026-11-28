package com.googlerman.razorpay.merchant.dto.response;

import com.googlerman.razorpay.common.enums.Environment;

import java.util.UUID;

public record ApiKeyGenerateResponse(UUID merchantId, String apiKey, String apiPassword, Environment environment) {
}
