package com.skulk.cms.adapter.configuration;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.encrypt.Encryptors;
import org.springframework.security.crypto.encrypt.TextEncryptor;

@Configuration
@EnableConfigurationProperties
@RequiredArgsConstructor
public class EncryptorConfig {
    @Value("${application.security.encrypt.password:defaulEncryptKey}")
    private String secretKey;

    @Value("${application.security.encrypt.salt:a1b2c3d4}")
    private String salt;

    @Bean
    public TextEncryptor textEncryptor() {
        return Encryptors.text(secretKey, salt);
    }
}
