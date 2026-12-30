package com.googlerman.razorpay.merchant.security;

import com.googlerman.razorpay.common.exceptions.RateLimitException;
import com.googlerman.razorpay.common.ratelimit.RateLimitResult;
import com.googlerman.razorpay.common.ratelimit.RateLimiter;
import com.googlerman.razorpay.merchant.cache.ApiKeyCache;
import com.googlerman.razorpay.merchant.cache.ApiKeyEntry;
import com.googlerman.razorpay.merchant.entity.ApiKey;
import com.googlerman.razorpay.merchant.repository.ApiKeyRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.coyote.BadRequestException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

@Component
@Slf4j
@RequiredArgsConstructor
public class ApiKeyAuthenticationFilter extends OncePerRequestFilter {

    private static final String BASIC_PREFIX = "Basic ";

    private final ApiKeyRepository apiKeyRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final HandlerExceptionResolver handlerExceptionResolver;
    private final MerchantContext merchantContext;
    private final ApiKeyCache apiKeyCache;
    private final RateLimiter rateLimiter;
    @Value("${app.rate-limit.method.use-case.api-key.request-per-minute:5}")
    private Integer maximumAllowedRequest;
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        log.info("Incoming request :{}", request.getRequestURI());
        try {
            String header = request.getHeader("Authorization");

            if (header == null || !header.startsWith(BASIC_PREFIX)) {
                filterChain.doFilter(request, response);
                return;
            }

            String[] credentials = decode(header);

            if (credentials == null) {
                throw new BadRequestException("Malformed API key Header");
            }

            String keyId = credentials[0];
            String rawSecret = credentials[1];

            ApiKeyEntry apiKeyEntry = apiKeyCache.get(keyId).orElseGet(() -> loadAndGetApiKey(keyId));

           // ApiKey apiKey = apiKeyRepository.findByKeyId(keyId).orElseThrow(() -> new BadRequestException("Invalid or missing API key"));
            if (apiKeyEntry==null || !apiKeyEntry.enabled() || !secretMatches(apiKeyEntry, rawSecret)) {
                throw new BadRequestException("Invalid or missing API key");
            }
            RateLimitResult rateLimitResult= rateLimiter.check("apikey:"+keyId,maximumAllowedRequest,60);


            if(!rateLimitResult.isAllowed()){
                throw new RateLimitException("Too many requests",rateLimitResult.retryAfterSeconds());
            }

            response.setHeader("X-RateLimit-Limit", String.valueOf(maximumAllowedRequest));
            response.setHeader("X-RateLimit-Remaining", String.valueOf(rateLimitResult.remaining()));





            var auth = new UsernamePasswordAuthenticationToken(keyId, null, List.of(new SimpleGrantedAuthority("API_KEY_ROLE")));

            SecurityContextHolder.getContext().setAuthentication(auth);
            merchantContext.setMerchantId(apiKeyEntry.merchantId());
            merchantContext.setKeyId(apiKeyEntry.keyId());
            filterChain.doFilter(request, response);
        } catch (Exception e) {
            handlerExceptionResolver.resolveException(request, response, null, e);
        }

    }

    private ApiKeyEntry loadAndGetApiKey(String keyId) {
        ApiKey apiKey = apiKeyRepository.findByKeyId(keyId).orElse(null);
         if(apiKey==null)return null;
        ApiKeyEntry apiKeyEntry = new ApiKeyEntry(
                apiKey.getId(),
                apiKey.getKeyId(),
                apiKey.getKeySecretHash(),
                apiKey.getPreviousKeySecretHash(),
                apiKey.isEnabled(),
                apiKey.getGracePeriodExpiresAt(),
                apiKey.getMerchant().getId(),
                apiKey.getEnvironment());
        apiKeyCache.put(keyId,apiKeyEntry);
        return apiKeyEntry;
    }

    private boolean secretMatches(ApiKeyEntry apiKeyEntry, String rawSecret) {
        if (passwordEncoder.matches(rawSecret, apiKeyEntry.keySecretHash())) {
            return true;
        }
        return apiKeyEntry.isGracePeriodValid()
                && apiKeyEntry.previousKeySecretHash() != null
                && passwordEncoder.matches(rawSecret, apiKeyEntry.previousKeySecretHash());
    }

    private String[] decode(String header) {
        String encoded = header.substring(BASIC_PREFIX.length());
        String decoded = new String(Base64.getDecoder().decode(encoded), StandardCharsets.UTF_8);

        int colon = decoded.indexOf(":");
        if (colon < 1) return null;
        return new String[]{decoded.substring(0, colon), decoded.substring(colon + 1)};
    }
}
