package com.googlerman.razorpay.vault.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.encrypt.AesBytesEncryptor;
import org.springframework.security.crypto.encrypt.BytesEncryptor;
import org.springframework.security.crypto.keygen.KeyGenerators;

import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

@Configuration
public class VaultCardConfiguration {

    @Value("${vault.master-key}")
    private  String masterKey;

    public static BytesEncryptor encryptToken(byte[] token){
        SecretKeySpec decKey= new SecretKeySpec(token,"AES");

        return new AesBytesEncryptor(decKey,KeyGenerators.secureRandom(12), AesBytesEncryptor.CipherAlgorithm.GCM);
    }

    @Bean
    public BytesEncryptor encryptDec(){
        byte[] masterKeyBytes= Base64.getDecoder().decode(masterKey);
        return encryptToken(masterKeyBytes);
    }
}
