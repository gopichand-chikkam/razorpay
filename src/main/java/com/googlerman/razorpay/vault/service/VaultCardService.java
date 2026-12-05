package com.googlerman.razorpay.vault.service;

import com.googlerman.razorpay.common.entity.Money;
import com.googlerman.razorpay.payment.processor.dto.PaymentProcessorResponse;
import com.googlerman.razorpay.vault.dto.request.TokenizeRequest;
import com.googlerman.razorpay.vault.dto.response.TokenResponse;
import jakarta.validation.Valid;

import java.util.Map;
import java.util.UUID;

public interface VaultCardService {

    TokenResponse tokenize(@Valid TokenizeRequest tokenizeRequest, UUID merchantId);

    PaymentProcessorResponse charge(UUID paymentID,String token, Money amount, Map<String, Object> methodDetails);
}
