package com.security.learn_spring_secuirty.models.security;

import com.security.learn_spring_secuirty.repository.InMemoryDatabase;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

public class AuthUserDetailService implements UserDetailsService {
    private final InMemoryDatabase inMemoryDatabase;
    public AuthUserDetailService(InMemoryDatabase inMemoryDatabase) {
        this.inMemoryDatabase = inMemoryDatabase;
    }
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return new AuthUser(inMemoryDatabase.getUserByUsername(username));
    }
}
