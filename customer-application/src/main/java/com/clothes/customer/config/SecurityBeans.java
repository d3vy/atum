package com.clothes.customer.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.client.endpoint.WebClientReactiveAuthorizationCodeTokenResponseClient;
import org.springframework.security.oauth2.client.oidc.authentication.OidcAuthorizationCodeReactiveAuthenticationManager;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcReactiveOAuth2UserService;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.context.NoOpServerSecurityContextRepository;

import static org.springframework.security.web.server.util.matcher.ServerWebExchangeMatchers.pathMatchers;

@Configuration
public class SecurityBeans {

    @Bean
    @Order(0)
    public SecurityWebFilterChain actuatorHealthSecurityWebFilterChain(ServerHttpSecurity http) {
        return http
                .securityMatcher(pathMatchers("/actuator/health", "/actuator/health/**"))
                .authorizeExchange(customizer -> customizer.anyExchange().permitAll())
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .securityContextRepository(NoOpServerSecurityContextRepository.getInstance())
                .build();
    }

    @Bean
    @Order(1)
    public SecurityWebFilterChain metricsSecurityWebFilterChain(ServerHttpSecurity http) {
        return http
                .securityMatcher(pathMatchers("/actuator/**"))
                .authorizeExchange(customizer -> customizer
                        .pathMatchers("/actuator/**").hasAuthority("SCOPE_metrics"))
                .oauth2ResourceServer(customizer -> customizer.jwt(Customizer.withDefaults()))
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .securityContextRepository(NoOpServerSecurityContextRepository.getInstance())
                .build();
    }


    @Bean
    @Order(2)
    public SecurityWebFilterChain securityWebFilterChain(
            ServerHttpSecurity http,
            OidcReactiveOAuth2UserService oidcReactiveOAuth2UserService) {
        WebClientReactiveAuthorizationCodeTokenResponseClient tokenResponseClient =
                new WebClientReactiveAuthorizationCodeTokenResponseClient();
        ReactiveAuthenticationManager authenticationManager =
                new OidcAuthorizationCodeReactiveAuthenticationManager(
                        tokenResponseClient,
                        oidcReactiveOAuth2UserService);
        return http
                .authorizeExchange(configurer -> configurer
                        .anyExchange().authenticated())
                .oauth2Login(oauth2 -> oauth2.authenticationManager(authenticationManager))
                .oauth2Client(Customizer.withDefaults())
                .build();
    }

    @Bean
    public OidcReactiveOAuth2UserService oidcReactiveOAuth2UserService() {
        OidcReactiveOAuth2UserService oidcReactiveOAuth2UserService = new OidcReactiveOAuth2UserService();
        oidcReactiveOAuth2UserService.setRetrieveUserInfo(request -> false);
        return oidcReactiveOAuth2UserService;
    }
}
