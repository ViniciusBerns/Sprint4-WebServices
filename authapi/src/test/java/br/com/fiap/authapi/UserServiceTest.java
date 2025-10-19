package br.com.fiap.authapi;

import br.com.fiap.authapi.dto.UserDTO;
import br.com.fiap.authapi.entity.Role;
import br.com.fiap.authapi.entity.User;
import br.com.fiap.authapi.repository.UserRepository;
import br.com.fiap.authapi.service.UserServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

/*
 * Testes unitários do UserService.
 * Inicialização via MockitoExtension para evitar problemas com openMocks.
 */
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Spy
    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @InjectMocks
    private UserServiceImpl userService;

    private <T> T fillFields(T obj, Map<String, Object> values) {
        values.forEach((name, value) -> {
            try {
                Field f = obj.getClass().getDeclaredField(name);
                f.setAccessible(true);
                f.set(obj, value);
            } catch (Exception e) {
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
            }
        });
        return obj;
    }

    @Test
    void create_user_success() {
        UserDTO dto = fillFields(new UserDTO(), Map.of(
                "username", "alice",
                "email", "alice@example.com",
                "password", "pass"
        ));

        User saved = User.builder()
                .id(10L)
                .username("alice")
                .email("alice@example.com")
                .password(passwordEncoder.encode("pass"))
                .roles(Set.of(Role.USER))
                .build();

        when(userRepository.save(any(User.class))).thenReturn(saved);

        UserDTO result = userService.create(dto);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(10L);
        assertThat(result.getUsername()).isEqualTo("alice");
        assertThat(result.getEmail()).isEqualTo("alice@example.com");
        assertThat(result.getRoles()).contains(Role.USER);
    }

    @Test
    void findById_existing_returnsDto() {
        User u = User.builder().id(5L).username("bob").email("b@b.com").roles(Set.of(Role.USER)).build();
        when(userRepository.findById(5L)).thenReturn(Optional.of(u));

        UserDTO dto = userService.findById(5L);

        assertThat(dto).isNotNull();
        assertThat(dto.getUsername()).isEqualTo("bob");
    }

    @Test
    void findAll_returnsList() {
        User u1 = User.builder().id(1L).username("u1").email("u1@e").roles(Set.of(Role.USER)).build();
        User u2 = User.builder().id(2L).username("u2").email("u2@e").roles(Set.of(Role.ADMIN)).build();
        when(userRepository.findAll()).thenReturn(List.of(u1, u2));

        List<UserDTO> list = userService.findAll();

        assertThat(list).hasSize(2);
        assertThat(list).extracting(UserDTO::getUsername).containsExactlyInAnyOrder("u1", "u2");
    }

    @Test
    void update_success_changesFields() {
        User existing = User.builder()
                .id(7L)
                .username("old")
                .email("old@e")
                .password(passwordEncoder.encode("oldpass"))
                .roles(Set.of(Role.USER))
                .build();

        when(userRepository.findById(7L)).thenReturn(Optional.of(existing));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserDTO dto = fillFields(new UserDTO(), Map.of(
                "username", "new",
                "password", "newpass"
        ));

        UserDTO updated = userService.update(7L, dto);

        assertThat(updated.getUsername()).isEqualTo("new");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void delete_delegatesToRepo() {
        doNothing().when(userRepository).deleteById(3L);
        userService.delete(3L);
        verify(userRepository).deleteById(3L);
    }
}
