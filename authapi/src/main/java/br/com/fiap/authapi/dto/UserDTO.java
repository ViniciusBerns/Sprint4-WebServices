package br.com.fiap.authapi.dto;

import br.com.fiap.authapi.entity.Role;
import lombok.Data;

import java.util.Set;

/**
 * DTO simples para User (não expõe senha em respostas).
 */
@Data
public class UserDTO {
    private Long id;
    private String username;
    private String email;
    private String password; // usado apenas em criação/atualização
    private Set<Role> roles;
}
