package br.com.fiap.authapi.service;

import br.com.fiap.authapi.dto.UserDTO;

import java.util.List;

/**
 * Interface de serviços para gerenciamento de usuários.
 */
public interface UserService {
    UserDTO create(UserDTO dto);
    UserDTO update(Long id, UserDTO dto);
    void delete(Long id);
    UserDTO findById(Long id);
    List<UserDTO> findAll();
}
