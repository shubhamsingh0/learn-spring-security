package com.security.learn_spring_secuirty.models.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.security.learn_spring_secuirty.models.dao.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class UserDto {
    private String username;
    private String emailId;
    private String phoneNumber;
    private String address;

    public UserDto(User user) {
        if (user != null && user.getUserInfo() != null) {
            this.username = user.getUserInfo().getUsername();
            this.emailId = user.getUserInfo().getEmailId();
            this.phoneNumber = user.getUserInfo().getPhoneNumber();
            this.address = user.getUserInfo().getAddress();
        }
    }
}
