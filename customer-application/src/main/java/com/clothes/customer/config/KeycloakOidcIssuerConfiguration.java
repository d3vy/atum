package com.clothes.customer.config;

import java.util.ArrayList;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.security.oauth2.client.OAuth2ClientProperties;
import org.springframework.boot.autoconfigure.security.oauth2.client.OAuth2ClientPropertiesMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.InMemoryReactiveClientRegistrationRepository;
import org.springframework.security.oauth2.client.registration.ReactiveClientRegistrationRepository;

@Configuration
@Profile("docker")
public class KeycloakOidcIssuerConfiguration {

    @Bean
    public ReactiveClientRegistrationRepository reactiveClientRegistrationRepository(
            OAuth2ClientProperties oauth2ClientProperties,
            @Value("${atum.oauth2.keycloak-public-issuer-uri}") String keycloakPublicIssuerUri) {
        Map<String, ClientRegistration> registrations = new OAuth2ClientPropertiesMapper(oauth2ClientProperties)
                .asClientRegistrations();
        ClientRegistration keycloakRegistration = registrations.get("keycloak");
        if (keycloakRegistration != null) {
            registrations.put(
                    "keycloak",
                    ClientRegistration.withClientRegistration(keycloakRegistration)
                            .issuerUri(keycloakPublicIssuerUri)
                            .build());
        }
        return new InMemoryReactiveClientRegistrationRepository(new ArrayList<>(registrations.values()));
    }
}
