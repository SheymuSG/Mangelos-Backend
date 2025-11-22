package com.mangelos.mangelos_api.model;

import lombok.Data;

@Data 
public class LoginRequest {
    private String email;
    private String password;
}