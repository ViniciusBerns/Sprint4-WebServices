package br.com.fiap.authapi.service;

import br.com.fiap.authapi.dto.AuthResponse;
import br.com.fiap.authapi.dto.LoginRequest;
import br.com.fiap.authapi.dto.RegisterRequest;

/**
 * Serviço de autenticação: login e registro.
 */
public interface AuthService {
    AuthResponse login(LoginRequest request);
    AuthResponse register(RegisterRequest request);
}
