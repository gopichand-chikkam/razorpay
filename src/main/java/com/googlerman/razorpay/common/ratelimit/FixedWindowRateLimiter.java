package com.googlerman.razorpay.common.ratelimit;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Conditional;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
@Slf4j
@ConditionalOnProperty(name = "app.rate-limit.method",havingValue = "fixed")
public class FixedWindowRateLimiter implements RateLimiter{

    private final StringRedisTemplate redisTemplate;
    @Override
    public RateLimitResult check(String key, int maxRequestAllowed, long windowSeconds) {

        String redisKey= "ratelimit:fixed:"+key;
        Long count=redisTemplate.opsForValue().increment(redisKey);

        if(count==null)return RateLimitResult.allowed(maxRequestAllowed);
        if(count==1){
            redisTemplate.expire( redisKey,Duration.ofSeconds(windowSeconds));
        }
        log.info("Window seconds: {}", windowSeconds);
        log.info("Expiry applied: {}", windowSeconds);
        log.info("Current TTL: {}", redisTemplate.getExpire(redisKey));
        if(count>maxRequestAllowed){
         Long ttl=   redisTemplate.getExpire(redisKey, TimeUnit.SECONDS);

            int retryAfter= (ttl!=null && ttl>0) ? ttl.intValue() : (int)windowSeconds;
            return RateLimitResult.denied(retryAfter);
        }

        return RateLimitResult.allowed((int) (maxRequestAllowed-count));
    }
}
