package com.security.learn_spring_secuirty.config;

import com.security.learn_spring_secuirty.RequestAuthenticator;
import com.security.learn_spring_secuirty.repository.InMemoryDatabase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.CsrfConfigurer;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFilter;

import java.util.List;
import java.util.Map;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // Request -> Authentication → AuthenticationManager (ProviderManager) → AuthenticationProvider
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
        User user = new User("foo", passwordEncoder().encode("bar"), List.of(new SimpleGrantedAuthority("ROLE_USER")));
//        return username -> user;
//        return new InMemoryUserDetailsManager(user);
        return userRepository::getUserByUsername;
    }

}
