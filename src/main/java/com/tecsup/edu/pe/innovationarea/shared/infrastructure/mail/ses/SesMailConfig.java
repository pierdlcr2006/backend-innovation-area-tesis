package com.tecsup.edu.pe.innovationarea.shared.infrastructure.mail.ses;

import com.tecsup.edu.pe.innovationarea.shared.infrastructure.mail.MailProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.http.urlconnection.UrlConnectionHttpClient;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sesv2.SesV2Client;

@Configuration
@ConditionalOnProperty(prefix = "shared.mail", name = "provider", havingValue = "ses")
public class SesMailConfig {

    @Bean
    public SesV2Client sesV2Client(MailProperties properties) {
        return SesV2Client.builder()
                .region(Region.of(properties.region()))
                .httpClientBuilder(UrlConnectionHttpClient.builder())
                .build();
    }
}
