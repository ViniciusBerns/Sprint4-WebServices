// java
package br.com.fiap.authapi;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import br.com.fiap.authapi.dto.UserDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Testes de integração protegidos por JWT.
 * Correção: evita chamadas a setters dos DTOs (uso de ObjectNode/JSON).
 */
@SpringBootTest
@AutoConfigureMockMvc
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper mapper;

    private String token;

    @BeforeEach
    void prepare() throws Exception {
        // registra um usuário e obtém token usando JSON (evita dependência de setters)
        ObjectNode register = mapper.createObjectNode();
        register.put("username", "ucint");
        register.put("email", "ucint@example.com");
        register.put("password", "pwd123");

        String regResp = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(register)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        // extrai token
        token = mapper.readTree(regResp).get("token").asText();
    }

    // Verifica que sem token a requisição é negada (401 Unauthorized)
    @Test
    void protectedEndpoint_withoutToken_returnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isUnauthorized());
    }

    // Verifica acesso autenticado e criação/listagem de usuários
    @Test
    void protectedEndpoint_withToken_allowsAccess() throws Exception {
        // listar (deve retornar 200)
        mockMvc.perform(get("/api/users")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));

        // criar novo usuário através do endpoint protegido (usa JSON)
        ObjectNode newUser = mapper.createObjectNode();
        newUser.put("username", "newu");
        newUser.put("email", "newu@example.com");
        newUser.put("password", "secret");

        mockMvc.perform(post("/api/users")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(newUser)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username", is("newu")));
    }
}
