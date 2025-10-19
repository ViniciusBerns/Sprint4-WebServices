package br.com.fiap.authapi.service;

import br.com.fiap.authapi.dto.AuthResponse;
import br.com.fiap.authapi.dto.LoginRequest;
import br.com.fiap.authapi.dto.RegisterRequest;
import br.com.fiap.authapi.entity.Role;
import br.com.fiap.authapi.entity.User;
import br.com.fiap.authapi.repository.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Set;

/**
 * Implementação do serviço de autenticação: registra e autentica usuários, gerando JWT.
 */
@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository repo;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthServiceImpl(UserRepository repo,
                           PasswordEncoder encoder,
                           AuthenticationManager authenticationManager,
                           JwtService jwtService) {
        this.repo = repo;
        this.encoder = encoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );
        String token = jwtService.generateToken(request.getUsername());
        return new AuthResponse(token);
    }

    @Override
    public AuthResponse register(RegisterRequest request) {
        if (repo.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Nome de usuário já existe");
        }
        if (repo.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email já cadastrado");
        }
        User u = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(encoder.encode(request.getPassword()))
                .roles(Set.of(Role.USER))
                .build();
        repo.save(u);
        String token = jwtService.generateToken(u.getUsername());
        return new AuthResponse(token);
    }
}
