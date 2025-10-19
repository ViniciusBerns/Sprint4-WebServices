package br.com.fiap.authapi;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AuthApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Test
	void registerLoginAndAccessProtected() throws Exception {
		String username = "testuser" + System.currentTimeMillis();
		String email = username + "@example.com";
		String password = "Secret123!";

		// 1) Register
		Map<String, String> registerBody = Map.of(
				"username", username,
				"email", email,
				"password", password
		);

		mockMvc.perform(post("/api/auth/register")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(registerBody)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.token").exists());

		// 2) Login
		Map<String, String> loginBody = Map.of(
				"username", username,
				"password", password
		);

		String loginResponse = mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(loginBody)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.token").exists())
				.andReturn()
				.getResponse()
				.getContentAsString();

		Map<?, ?> loginMap = objectMapper.readValue(loginResponse, Map.class);
		String token = (String) loginMap.get("token");

		// 3) Access protected endpoint
		mockMvc.perform(get("/api/users/me")
						.header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.username").value(username));
	}

	@Test
	void accessProtectedWithoutTokenShouldBeForbiddenOrUnauthorized() throws Exception {
		mockMvc.perform(get("/api/users/me"))
				.andExpect(status().is4xxClientError());
	}
}
