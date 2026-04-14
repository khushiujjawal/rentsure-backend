package com.rentsure.backend.auth.dto;

import com.rentsure.backend.user.entity.Role;
import lombok.Data;

@Data
public class RegisterRequest {
    private String name;
    private String email;
    private String password;
    private Role role;
}