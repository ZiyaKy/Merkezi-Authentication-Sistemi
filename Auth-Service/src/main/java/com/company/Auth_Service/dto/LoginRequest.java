package com.company.Auth_Service.dto;

import lombok.Data;

@Data
public class LoginRequest {
    private String email;
    private String password;
    private String ipAddress;
}

