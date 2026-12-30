package com.googlerman.razorpay.common.exceptions;

import com.googlerman.razorpay.common.ratelimit.RateLimitResult;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Getter

public class RateLimitException extends RuntimeException{

    private final int retryAfterSeconds;
    private final int remaining;
    public RateLimitException (String message,int retryAfterSeconds){
        super(message);
        this.retryAfterSeconds= retryAfterSeconds;
        this.remaining= 0;
    }
}
