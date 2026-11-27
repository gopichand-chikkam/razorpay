package com.googlerman.razorpay.merchant.service.impl;

import com.googlerman.razorpay.common.enums.MerchantStatus;
import com.googlerman.razorpay.common.enums.UserRole;
import com.googlerman.razorpay.common.exceptions.DuplicateFoundException;
import com.googlerman.razorpay.merchant.dto.request.MerchantSignUpRequest;
import com.googlerman.razorpay.merchant.dto.response.MerchantResponse;
import com.googlerman.razorpay.merchant.entity.AppUser;
import com.googlerman.razorpay.merchant.entity.Merchant;
import com.googlerman.razorpay.merchant.repository.AppUserRepository;
import com.googlerman.razorpay.merchant.repository.MerchantRepository;
import com.googlerman.razorpay.merchant.service.AuthService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;


@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final MerchantRepository merchantRepository;
    private final AppUserRepository appUserRepository;

    @Override
    @Transactional
    public MerchantResponse signUp(MerchantSignUpRequest request) {
        if (merchantRepository.existsByEmail(request.email())) {
            throw new DuplicateFoundException(  "DUPLICATE_MERCHANT_EMAIL","Merchant is already registered with this email id");
        }
        Merchant merchant = Merchant.builder()
                .name(request.name())
                .email(request.email())
                .business_name(request.businessName())
                .business_type(request.businessType())
                .status(MerchantStatus.PENDING_KYC)
                .created_at(LocalDateTime.now())
                .build();

        merchant = merchantRepository.save(merchant);

        AppUser appUser = AppUser.builder()
                .merchant(merchant)
                .email(request.email())
                .passwordHash(request.password())
                .userRole(UserRole.OWNER)
                .build();
        appUser = appUserRepository.save(appUser);
        return new MerchantResponse(merchant.getId(),
                merchant.getName(), merchant.getEmail(),
                merchant.getBusiness_name(), merchant.getBusiness_type(),
                merchant.getStatus());
    }
}
