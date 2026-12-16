package com.googlerman.razorpay.merchant.service.impl;

import com.googlerman.razorpay.common.enums.MerchantStatus;
import com.googlerman.razorpay.common.enums.UserRole;
import com.googlerman.razorpay.common.exceptions.DuplicateFoundException;
import com.googlerman.razorpay.common.exceptions.ResourceNotFoundException;
import com.googlerman.razorpay.merchant.dto.request.LoginRequest;
import com.googlerman.razorpay.merchant.dto.request.MerchantSignUpRequest;
import com.googlerman.razorpay.merchant.dto.response.LoginResponse;
import com.googlerman.razorpay.merchant.dto.response.MerchantResponse;
import com.googlerman.razorpay.merchant.entity.AppUser;
import com.googlerman.razorpay.merchant.entity.Merchant;
import com.googlerman.razorpay.merchant.repository.AppUserRepository;
import com.googlerman.razorpay.merchant.repository.MerchantRepository;
import com.googlerman.razorpay.merchant.security.JwtUtil;
import com.googlerman.razorpay.merchant.service.AuthService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final MerchantRepository merchantRepository;
    private final AppUserRepository appUserRepository;

    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @Override
    @Transactional
    public MerchantResponse signUp(MerchantSignUpRequest request) {
        if (merchantRepository.existsByEmail(request.email())) {
            throw new DuplicateFoundException("DUPLICATE_MERCHANT_EMAIL", "Merchant is already registered with this email id");
        }
        Merchant merchant = Merchant.builder()
                .name(request.name())
                .email(request.email())
                .business_name(request.businessName())
                .business_type(request.businessType())
                .status(MerchantStatus.PENDING_KYC)
                .build();

        merchant = merchantRepository.save(merchant);

        AppUser appUser = AppUser.builder()
                .merchant(merchant)
                .email(request.email())
                .passwordHash(passwordEncoder.encode(request.password()))
                .userRole(UserRole.OWNER)
                .build();
        appUser = appUserRepository.save(appUser);
        return new MerchantResponse(merchant.getId(),
                merchant.getName(), merchant.getEmail(),
                merchant.getBusiness_name(), merchant.getBusiness_type(),
                merchant.getStatus());
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.email(), request.password()));
            log.info("isAuthanicated");
        } catch (AuthenticationException e) {
            throw new RuntimeException(e);
        }
        AppUser appUser = appUserRepository.findByEmail(request.email()).orElseThrow(() -> new ResourceNotFoundException("USER NOT FOUND: " + request.email()));
        String accessToken = jwtUtil.generateAccessToken(request.email(), appUser.getMerchant().getId(), appUser.getUserRole().toString());
        return new LoginResponse(accessToken);
    }
}
