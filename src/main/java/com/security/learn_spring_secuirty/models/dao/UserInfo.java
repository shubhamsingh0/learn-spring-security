package com.security.learn_spring_secuirty.models.dao;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserInfo {
    private String username;
    private String emailId;
    private String phoneNumber;
    private String address;
}
