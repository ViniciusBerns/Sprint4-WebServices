package br.com.fiap.authapi.dto;

import lombok.Data;

/**
 * DTO para login.
 */
@Data
public class LoginRequest {
    private String username;
    private String password;
}
