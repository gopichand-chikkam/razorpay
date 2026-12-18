package com.googlerman.razorpay.merchant.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@RequiredArgsConstructor
public class WebSecurityConfig {
     private static final String[] JWT_ROUTES={"/v1/auth/**","/v1/merchants/**","/v1/admin/**","/actuator/**"};
     private static final String[] API_KEY_ROUTES={"/v1/order/**","/v1/payment/**","/v1/vault/**"};

     private final JwtAuthenticationFilter jwtAuthenticationFilter;
     private final ApiKeyAuthenticationFilter apiKeyAuthenticationFilter;
    @Bean
    public SecurityFilterChain jwtSecurityChain(HttpSecurity httpSecurity) {
        return httpSecurity
                .csrf(crf -> crf.disable())
                .securityMatcher(JWT_ROUTES)
                .formLogin(form -> form.disable())
                .authorizeHttpRequests(requestMatcher -> requestMatcher.requestMatchers("/v1/auth/signup","/v1/auth/login").permitAll().anyRequest().authenticated())
                .sessionManagement(mng -> mng.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public SecurityFilterChain ApiKeyChain(HttpSecurity httpSecurity) {
        return httpSecurity
                .csrf(crf -> crf.disable())
                .securityMatcher(API_KEY_ROUTES)
                .formLogin(form -> form.disable())
                .authorizeHttpRequests(requestMatcher -> requestMatcher.anyRequest().authenticated())
                .sessionManagement(mng -> mng.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(apiKeyAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(MerchantUserDetailsService merchantUserDetailsService,PasswordEncoder passwordEncoder){
        DaoAuthenticationProvider provider= new DaoAuthenticationProvider(merchantUserDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return new ProviderManager(provider);
    }
}
