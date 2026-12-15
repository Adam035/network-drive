package io.github.adam035.networkdrive.infrastructure.tink.config;

import com.google.crypto.tink.RegistryConfiguration;
import com.google.crypto.tink.hybrid.HybridConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.security.GeneralSecurityException;

@Configuration
public class TinkConfiguration {

    @Bean
    public com.google.crypto.tink.Configuration tinkRegistry() throws GeneralSecurityException {
        HybridConfig.register();
        return RegistryConfiguration.get();
    }

}
