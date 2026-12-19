package com.skulk.cms.adapter.security;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.encrypt.TextEncryptor;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
public class EncryptorService {

    private final TextEncryptor encryptor;

    @Value("${application.security.encrypt.password:chavePadraoDev123}")
    private String secretKey;

    public String encryptEmail(String fullEmail) {
        if (fullEmail == null || !fullEmail.contains("@")) {
            throw new IllegalArgumentException("E-mail inválido");
        }
        int atIndex = fullEmail.indexOf("@");
        String localPart = fullEmail.substring(0, atIndex);
        String domainPart = fullEmail.substring(atIndex);

        return encryptor.encrypt(localPart) + domainPart;
    }

    public String decryptEmail(String encryptedEmail) {
        if (encryptedEmail == null || !encryptedEmail.contains("@")) {
            throw new IllegalArgumentException("E-mail inválido");
        }
        int atIndex = encryptedEmail.indexOf("@");
        String encryptedLocalPart = encryptedEmail.substring(0, atIndex);
        String domainPart = encryptedEmail.substring(atIndex);

        return encryptor.decrypt(encryptedLocalPart) + domainPart;
    }

    public String hashEmail(String email) {
        if (email == null) return null;
        try {
            String normalizedEmail = email.trim().toLowerCase();
            Mac hmac = Mac.getInstance("HmacSHA256");
            SecretKeySpec keySpec = new SecretKeySpec(
                    secretKey.getBytes(StandardCharsets.UTF_8),
                    "HmacSHA256"
            );
            hmac.init(keySpec);
            byte[] hashBytes = hmac.doFinal(normalizedEmail.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashBytes);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao gerar o hash do e-mail", e);
        }
    }
}