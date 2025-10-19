// java
package br.com.fiap.authapi;

import br.com.fiap.authapi.dto.AuthResponse;
import br.com.fiap.authapi.dto.LoginRequest;
import br.com.fiap.authapi.dto.RegisterRequest;
import br.com.fiap.authapi.entity.Role;
import br.com.fiap.authapi.entity.User;
import br.com.fiap.authapi.repository.UserRepository;
import br.com.fiap.authapi.security.JwtUtil;
import br.com.fiap.authapi.service.AuthServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

/*
 * Testes unitários do AuthService.
 * Inicialização via MockitoExtension para evitar problemas com openMocks.
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtUtil jwtUtil;

    @Spy
    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @InjectMocks
    private AuthServiceImpl authService;

    private <T> T fillFields(T obj, Map<String, Object> values) {
        values.forEach((name, value) -> {
            try {
                Field f = obj.getClass().getDeclaredField(name);
                f.setAccessible(true);
                f.set(obj, value);
            } catch (NoSuchFieldException e) {
                Class<?> c = obj.getClass();
                boolean set = false;
                while (c.getSuperclass() != null && !set) {
                    c = c.getSuperclass();
                    try {
                        Field f = c.getDeclaredField(name);
                        f.setAccessible(true);
                        f.set(obj, value);
                        set = true;
                    } catch (Exception ignored) {}
                }
                if (!set) throw new RuntimeException(e);
            } catch (IllegalAccessException ex) {
                throw new RuntimeException(ex);
            }
        });
        return obj;
    }

    @Test
    void register_success_returnsToken() {
        RegisterRequest req = fillFields(new RegisterRequest(), Map.of(
                "username", "john",
                "email", "john@example.com",
                "password", "secret"
        ));

        when(userRepository.existsByUsername("john")).thenReturn(false);
        when(userRepository.existsByEmail("john@example.com")).thenReturn(false);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        User saved = User.builder()
                .id(1L)
                .username("john")
                .email("john@example.com")
                .password(passwordEncoder.encode("secret"))
                .roles(Set.of(Role.USER))
                .build();
        when(userRepository.save(any(User.class))).thenReturn(saved);
        when(jwtUtil.generateToken("john")).thenReturn("tok");

        AuthResponse resp = authService.register(req);

        assertThat(resp).isNotNull();
        assertThat(resp.getToken()).isEqualTo("tok");
        verify(userRepository).save(captor.capture());
        assertThat(captor.getValue().getUsername()).isEqualTo("john");
        assertThat(passwordEncoder.matches("secret", captor.getValue().getPassword())).isTrue();
    }

    @Test
    void register_duplicateUsername_throws() {
        RegisterRequest req = fillFields(new RegisterRequest(), Map.of(
                "username", "john",
                "email", "john2@example.com",
                "password", "secret"
        ));

        when(userRepository.existsByUsername("john")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(req))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Nome de usuário já existe");
    }

    @Test
    void login_success_returnsToken() {
        LoginRequest req = fillFields(new LoginRequest(), Map.of(
                "username", "john",
                "password", "secret"
        ));

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(new UsernamePasswordAuthenticationToken("john", null, null));
        when(jwtUtil.generateToken("john")).thenReturn("tok-123");

        AuthResponse resp = authService.login(req);

        assertThat(resp).isNotNull();
        assertThat(resp.getToken()).isEqualTo("tok-123");
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
    }

    @Test
    void login_invalidCredentials_throws() {
        LoginRequest req = fillFields(new LoginRequest(), Map.of(
                "username", "john",
                "password", "wrong"
        ));

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new RuntimeException("Bad creds"));

        assertThatThrownBy(() -> authService.login(req))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Bad creds");
    }
}
