package com.security.learn_spring_secuirty;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class RequestAuthenticator extends OncePerRequestFilter {


    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        // inspect request and perform authentication

        System.out.println("In filter.............");
        // reject if authentication fails
        System.out.println(request.getHeader("Authorization"));
        // invoke next filter if authentication is successful
        filterChain.doFilter(request, response);
        // perform operation on response if required [Optional]

    }
}
