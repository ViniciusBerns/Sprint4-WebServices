package br.com.fiap.authapi.dto;

import lombok.Data;

/**
 * DTO para registro.
 */
@Data
public class RegisterRequest {
    private String username;
    private String email;
    private String password;
}
