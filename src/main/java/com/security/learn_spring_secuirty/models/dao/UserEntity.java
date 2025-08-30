package com.security.learn_spring_secuirty.models.dao;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;

public interface UserEntity extends UserDetails {
    void setPassword(String password);
    void setAuthorities(Collection<? extends GrantedAuthority> authorities);
}
