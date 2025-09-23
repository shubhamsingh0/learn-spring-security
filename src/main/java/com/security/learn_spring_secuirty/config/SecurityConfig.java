package com.security.learn_spring_secuirty.config;

import com.security.learn_spring_secuirty.RequestAuthenticator;
import com.security.learn_spring_secuirty.repository.InMemoryDatabase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.CsrfConfigurer;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFilter;

import java.util.List;
import java.util.Map;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // Request -> Authentication → AuthenticationManager (ProviderManager) → AuthenticationProvider
    // When a request is made to a secured endpoint, the AuthenticationFilter intercepts the request and attempts to authenticate the user.
    // It does this by extracting the credentials (e.g., username and password) from the request and creating an Authentication object.
    // Based on authorization header it will decide which authentication provider to use. The Authentication object is then passed to the AuthenticationManager for authentication.
    // The AuthenticationManager is responsible for managing multiple AuthenticationProvider instances.
    // It iterates through the configured providers and delegates the authentication process to each provider until one of them successfully authenticates the user or all providers have been tried.
    // Each AuthenticationProvider is responsible for a specific authentication mechanism (e.g., username/password, token-based, etc.).
    // It checks the which provider supports the given Authentication object and calls authenticate method of that provider to authenticate using authentication obj.
    // For e.g DaoAuthenticationProvider will use UserDetailsService to load user details from database and then compare the password.

    // DefaultSecurityFilterChain implements SecurityFilterChain and is the default implementation used by Spring Security. It represents a chain of security filters that are applied to incoming requests.
    // On startup spring security will create a default security filter chain with a set of predefined filters that handle various security concerns, such as authentication, authorization, CSRF protection, etc.
    // then these filters are applied in a specific order to incoming requests to ensure that security measures are enforced consistently.

    // Authentication impl object contains principal, credentials, authorities, details, isAuthenticated, it holds the auth request as well as result of auth action

    // AuthenticationProvider managed by ProviderManager which is an AuthenticationManager impl tells which
    // provider to use for authentication based on the type of Authentication object passed to it. It uses
    // Since By the time Authentication object reaches the ProviderManager, it has already been populated with the necessary information extracted from the request.
    // and you can create custom AuthenticationProvider by implementing the interface and overriding the authenticate and supports methods.

    // UsernamePasswordAuthenticationToken(Not authenticated) -> AuthenticationManager -> DaoAuthenticationProvider ->
    // UserDetailsService -> loadUserByUsername() -> UserDetails + passwordEncoder.matches() -> UsernamePasswordAuthenticationToken(Authenticated) ->
    // AuthenticationManager -> AuthenticationFilter -> SecurityContextHolder

    // Filter for security decisions on HTTP Requests
    // Authentication is the domain language for spring security
    // AuthenticationProvider to validate credentials
    // For Custom Login => Filter + AuthenticationProvider
    // https://2024.springio.net/slides/spring-security-architecture-principles-springio24.pdf

    // What is the use of SecurityContextHolder?
    // 1. It holds the authentication object after successful authentication so that it can be used anywhere in the current executing thread. It doesn't propagate to child threads or async threads.
    // 2. It provides a way to access the currently authenticated user's details and authorities.
    // 3. @PreAuthorize and @PostAuthorize annotations use SecurityContextHolder to extract the authentication and verifying method-level
    //    security checks based on the user's roles and permissions. [Generally Not Recommended, unless very sensitive method]
    //    instead use endpoint based security using HttpSecurity config for authorization

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity httpSecurity) throws Exception {
        return httpSecurity
                .csrf(CsrfConfigurer::disable)
                .authorizeHttpRequests((authorize)->
                {
                    authorize.requestMatchers("/login").permitAll();
                    authorize.requestMatchers("/user/*").authenticated();
                    authorize.requestMatchers("/admin/*").authenticated();
                    authorize.anyRequest().authenticated();
                })
                // Customizers
                .httpBasic(Customizer.withDefaults())
                .addFilterBefore(new RequestAuthenticator(), AuthenticationFilter.class)
                .build();

    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        String secret = System.getenv("SECRET");
        return new DelegatingPasswordEncoder("pbkdf2", Map.of("pbkdf2",
                new Pbkdf2PasswordEncoder(secret, 10, 16, Pbkdf2PasswordEncoder.SecretKeyFactoryAlgorithm.PBKDF2WithHmacSHA512)));
    }

    @Bean
    public UserDetailsService userDetailsService(InMemoryDatabase userRepository) {
//        User user = new User("foo", passwordEncoder().encode("bar"), List.of(new SimpleGrantedAuthority("ROLE_USER")));
//        return username -> user;
//        return new InMemoryUserDetailsManager(user);
        return userRepository::getUserByUsername;
    }

}
