package com.googlerman.razorpay.common.cache;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;

@Configuration
public class CacheConfig {

    @Bean
    public StringRedisTemplate stringRedisTemplateRedis(RedisConnectionFactory  redisConnectionFactory){
        return new StringRedisTemplate(redisConnectionFactory);
    }
}
