package com.security.learn_spring_secuirty.controller;

import com.security.learn_spring_secuirty.models.ApiResponseDto;
import com.security.learn_spring_secuirty.models.dto.UserDto;
import com.security.learn_spring_secuirty.repository.InMemoryDatabase;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
@RequestMapping("/v1")
public class UserController {

    private final InMemoryDatabase inMemoryDatabase;

    public UserController(InMemoryDatabase inMemoryDatabase) {
        this.inMemoryDatabase = inMemoryDatabase;
    }

    @GetMapping("/user/{username}/details")
    public ApiResponseDto<UserDto> user(@PathVariable("username") String username, Authentication authentication, HttpServletRequest request, HttpServletResponse response) {
        SecurityContext newContext = SecurityContextHolder.createEmptyContext();
        newContext.setAuthentication(authentication);
        SecurityContextHolder.setContext(newContext);
        // In past till Spring 5 it used to save context and gave the session cookie and user used to remain logged in for subsequent requests. But now we need to do it manually.
        // To persist login across multiple requests we need to save the security context in session or cookie. Earlier in Spring 5 it was handled automatically.
        SecurityContextRepository securityContextRepository = new HttpSessionSecurityContextRepository();
        securityContextRepository.saveContext(newContext, request, response);
        UserDto userDto = new UserDto();
        try {
            userDto = new UserDto(inMemoryDatabase.getUserByUsername(username));
        } catch (UsernameNotFoundException e) {
            return new ApiResponseDto<>(userDto, Instant.now().toString(), "500", "", e.getMessage());
        }
        return new ApiResponseDto<>(userDto, Instant.now().toString(), "200", "Success", "");
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/logout-success")
    public String logout() {
        return "logout";
    }
}
