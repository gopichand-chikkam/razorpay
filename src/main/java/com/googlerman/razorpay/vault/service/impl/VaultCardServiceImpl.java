package com.googlerman.razorpay.vault.service.impl;

import com.googlerman.razorpay.common.entity.Money;
import com.googlerman.razorpay.common.enums.CardBrand;
import com.googlerman.razorpay.common.exceptions.ResourceNotFoundException;
import com.googlerman.razorpay.common.utils.Randomizer;
import com.googlerman.razorpay.payment.processor.dto.PaymentProcessorRequest;
import com.googlerman.razorpay.payment.processor.dto.PaymentProcessorResponse;
import com.googlerman.razorpay.payment.processor.strategy.PaymentProcessorRouter;
import com.googlerman.razorpay.vault.config.VaultCardConfiguration;
import com.googlerman.razorpay.vault.dto.request.TokenizeRequest;
import com.googlerman.razorpay.vault.dto.response.TokenResponse;
import com.googlerman.razorpay.vault.entity.CardToken;
import com.googlerman.razorpay.vault.entity.VaultCard;
import com.googlerman.razorpay.vault.repository.CardTokenRepository;
import com.googlerman.razorpay.vault.repository.VaultCardRepository;
import com.googlerman.razorpay.vault.service.VaultCardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.encrypt.BytesEncryptor;
import org.springframework.security.crypto.keygen.KeyGenerators;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class VaultCardServiceImpl implements VaultCardService {
    private final VaultCardRepository vaultCardRepository;
    private final CardTokenRepository cardTokenRepository;
    private final BytesEncryptor encryptorDec;
    private final PaymentProcessorRouter paymentProcessorRouter; //Todo when convert to microservices we change to feigen client

    @Override
    public TokenResponse tokenize(TokenizeRequest tokenizeRequest, UUID merchantId) {
        String lastFour = tokenizeRequest.pan().substring(tokenizeRequest.pan().length() - 4);
        String bin = tokenizeRequest.pan().substring(0, 6);
        CardBrand cardBrand = detectCardBrand(tokenizeRequest.pan());

        byte[] byteDec = KeyGenerators.secureRandom(32).generateKey();
        byte[] encryptedPan = VaultCardConfiguration.encryptToken(byteDec)
                .encrypt(tokenizeRequest.pan().getBytes(StandardCharsets.UTF_8));

        byte[] encryptedDec = encryptorDec.encrypt(byteDec);

        VaultCard vaultCard = VaultCard.builder()
                .bin(bin)
                .lastFour(lastFour)
                .brand(cardBrand)
                .encryptedPan(encryptedPan)
                .encryptedDek(encryptedDec)
                .cardHolderName(tokenizeRequest.cardHolderName())
                .expiryMonth(tokenizeRequest.expiryMonth().toString())
                .expiryYear(tokenizeRequest.expiryYear().toString())
                .build();
        vaultCard = vaultCardRepository.save(vaultCard);

        String usageToken = "tok_" + Randomizer.getRandomSecretKey(32);

        CardToken cardToken = CardToken.builder()
                .token(usageToken)
                .vaultCard(vaultCard)
                .customerId(tokenizeRequest.customerId())
                .merchantId(merchantId)
                .build();
        cardToken = cardTokenRepository.save(cardToken);

        return new TokenResponse(
                usageToken,
                lastFour,
                cardBrand,
                tokenizeRequest.expiryMonth(),
                tokenizeRequest.expiryYear());
    }

    @Override
    public PaymentProcessorResponse charge(UUID paymentID, String token, Money amount, Map<String, Object> methodDetails) {
        byte[] panBytes = null;
        try {
            CardToken cardToken = cardTokenRepository.findByTokenAndRevokedAtIsNull(token).orElseThrow(() -> new ResourceNotFoundException("Invalid Card Details"));
            VaultCard vaultCard = cardToken.getVaultCard();

            byte[] encryptedDec = encryptorDec.decrypt(vaultCard.getEncryptedDek());
            panBytes = VaultCardConfiguration.encryptToken(encryptedDec).decrypt(vaultCard.getEncryptedPan());

            String pan = new String(panBytes, StandardCharsets.UTF_8);
            String expiry = vaultCard.getExpiryMonth() + "/" + vaultCard.getExpiryYear();


            PaymentProcessorRequest paymentProcessorRequest = PaymentProcessorRequest.card(paymentID, amount, methodDetails, pan, expiry);
            PaymentProcessorResponse paymentProcessorResponse = paymentProcessorRouter.charge(paymentProcessorRequest);
            log.info("Vault charge registered, token={}****", token.substring(0, 4));
            Arrays.fill(panBytes, (byte) 0);
            return paymentProcessorResponse;
        } catch (Exception e) {
            return new PaymentProcessorResponse.Failure("VAULT_CHARGE_FAILED", e.getMessage());
        } finally {
            if (panBytes != null) Arrays.fill(panBytes, (byte) 0);
        }

    }

    private CardBrand detectCardBrand(String pan) {

        if (pan.startsWith("4")) return CardBrand.VISA;
        if (pan.startsWith("5") || pan.startsWith("2")) return CardBrand.MASTERCARD;
        if (pan.startsWith("37") || pan.startsWith("34")) return CardBrand.AMEX;
        return CardBrand.RUPAY;
    }
}
