package br.com.fiap.authapi.service;

import br.com.fiap.authapi.dto.UserDTO;
import br.com.fiap.authapi.entity.Role;
import br.com.fiap.authapi.entity.User;
import br.com.fiap.authapi.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Implementação do UserService com mapeamento simples entre DTO e entidade.
 */
@Service
public class UserServiceImpl implements UserService {

    private final UserRepository repo;
    private final BCryptPasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository repo, BCryptPasswordEncoder passwordEncoder) {
        this.repo = repo;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserDTO create(UserDTO dto) {
        User user = User.builder()
                .username(dto.getUsername())
                .email(dto.getEmail())
                .password(passwordEncoder.encode(dto.getPassword()))
                .roles(dto.getRoles() == null ? Set.of(Role.USER) : dto.getRoles())
                .build();
        User saved = repo.save(user);
        return toDto(saved);
    }

    @Override
    public UserDTO update(Long id, UserDTO dto) {
        User user = repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado"));
        if (dto.getUsername() != null) user.setUsername(dto.getUsername());
        if (dto.getEmail() != null) user.setEmail(dto.getEmail());
        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
        if (dto.getRoles() != null) user.setRoles(dto.getRoles());
        return toDto(repo.save(user));
    }

    @Override
    public void delete(Long id) {
        repo.deleteById(id);
    }

    @Override
    public UserDTO findById(Long id) {
        return repo.findById(id).map(this::toDto).orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado"));
    }

    @Override
    public List<UserDTO> findAll() {
        return repo.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    private UserDTO toDto(User u) {
        UserDTO dto = new UserDTO();
        dto.setId(u.getId());
        dto.setUsername(u.getUsername());
        dto.setEmail(u.getEmail());
        dto.setRoles(u.getRoles());
        // Não expor senha
        return dto;
    }
}
