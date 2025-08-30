package com.security.learn_spring_secuirty.controller;

import com.security.learn_spring_secuirty.models.ApiResponseDto;
import com.security.learn_spring_secuirty.models.dto.UserDto;
import com.security.learn_spring_secuirty.repository.InMemoryDatabase;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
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
    public ApiResponseDto<UserDto> user(@PathVariable("username") String username) {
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
