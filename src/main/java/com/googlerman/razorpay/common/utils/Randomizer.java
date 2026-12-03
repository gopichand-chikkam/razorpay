package com.googlerman.razorpay.common.utils;


import java.security.SecureRandom;
import java.util.Base64;


public class Randomizer {
         public static final SecureRandom SECURE_RANDOM= new SecureRandom();
    public static String getRandomSecretKey(Integer length){
        byte[] bufArray= new byte[length];
        SECURE_RANDOM.nextBytes(bufArray);
        return Base64.getEncoder().withoutPadding().encodeToString(bufArray);
    }
}
