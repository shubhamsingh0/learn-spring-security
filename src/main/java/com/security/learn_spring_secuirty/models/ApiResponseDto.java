package com.security.learn_spring_secuirty.models;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class ApiResponseDto<T> {
    private T data;
    private String timestamp;
    private String statusCode;
    private String message;
    private String error;
}
