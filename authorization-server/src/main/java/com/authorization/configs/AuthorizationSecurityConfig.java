package com.authorization.configs;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.server.authorization.client.InMemoryRegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.client.JdbcRegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.config.annotation.web.configuration.OAuth2AuthorizationServerConfiguration;
import org.springframework.security.oauth2.server.authorization.config.annotation.web.configurers.OAuth2AuthorizationServerConfigurer;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;

import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import java.util.Set;

@Configuration
public class AuthorizationSecurityConfig {

    // RegisteredClientRepository is an interface in Spring Security OAuth2 that manages OAuth2 clients. Whenever you register a new client application that wants to interact with your authorization server,
    // you need to store its details (like client ID, client secret, redirect URIs, scopes, etc.) somewhere. This is where RegisteredClientRepository comes into play.
    @Bean
    public RegisteredClientRepository registeredClientRepository() {
        Set<String> scopes = Set.of("read", "write", "delete");
        RegisteredClient registeredClient = RegisteredClient
                .withId("client_1")
                .authorizationGrantType(AuthorizationGrantType.CLIENT_CREDENTIALS)
                .clientIdIssuedAt(Instant.now())
                .clientName("Client_1")
                .clientSecret("test")
                .scope("read")
                .scope("write")
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                .clientSettings(ClientSettings.builder().requireAuthorizationConsent(true).build())
                .redirectUri("http://localhost:8080/login/oauth2/code/client_1")
                .build();
        return new InMemoryRegisteredClientRepository(registeredClient); // JdbcRegisteredClientRepository is also available to store in DB

    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        String secret = System.getenv("SECRET");
        return new DelegatingPasswordEncoder("pbkdf2", Map.of("pbkdf2",
                new Pbkdf2PasswordEncoder(secret, 10, 16, Pbkdf2PasswordEncoder.SecretKeyFactoryAlgorithm.PBKDF2WithHmacSHA512)));
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecuritySecurity) throws Exception {
        OAuth2AuthorizationServerConfigurer oAuth2AuthorizationServerConfigurer = OAuth2AuthorizationServerConfigurer.authorizationServer();
        return httpSecuritySecurity
                .securityMatcher(oAuth2AuthorizationServerConfigurer.getEndpointsMatcher())
                .with(oAuth2AuthorizationServerConfigurer, (authorizationServer) -> authorizationServer.oidc(Customizer.withDefaults()))
                .authorizeHttpRequests((authorize) -> authorize.anyRequest().authenticated())
                .build();

    }

}


