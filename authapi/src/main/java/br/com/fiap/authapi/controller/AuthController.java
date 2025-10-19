package br.com.fiap.authapi.controller;

import br.com.fiap.authapi.dto.AuthResponse;
import br.com.fiap.authapi.dto.LoginRequest;
import br.com.fiap.authapi.dto.RegisterRequest;
import br.com.fiap.authapi.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Endpoints para registro e login.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService svc) {
        this.authService = svc;
    }

    @Operation(summary = "Registra novo usuário")
    @ApiResponse(responseCode = "200", description = "Usuário registrado com token")
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request) {
        AuthResponse resp = authService.register(request);
        return ResponseEntity.ok(resp);
    }

    @Operation(summary = "Autentica usuário e retorna JWT")
    @ApiResponse(responseCode = "200", description = "Autenticado com sucesso")
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        AuthResponse resp = authService.login(request);
        return ResponseEntity.ok(resp);
    }
}
