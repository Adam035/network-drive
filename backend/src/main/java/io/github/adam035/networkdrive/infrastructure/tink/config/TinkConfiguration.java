package io.github.adam035.networkdrive.infrastructure.tink.config;

import com.google.crypto.tink.RegistryConfiguration;
import com.google.crypto.tink.hybrid.HybridConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.security.GeneralSecurityException;
import java.util.Base64;

@Configuration
public class TinkConfiguration {

    @Bean
    public byte[] tinkSecret(@Value("${tink.secret}") String tinkSecretBase64) {
        return Base64.getUrlDecoder().decode(tinkSecretBase64);
    }

    @Bean
    public com.google.crypto.tink.Configuration tinkRegistry() throws GeneralSecurityException {
        HybridConfig.register();
        return RegistryConfiguration.get();
    }

}
