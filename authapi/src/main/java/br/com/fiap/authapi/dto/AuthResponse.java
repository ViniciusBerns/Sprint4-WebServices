package br.com.fiap.authapi.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Retorno com token JWT.
 */
@Data
@AllArgsConstructor
public class AuthResponse {
    private String token;
}
