package br.com.fiap.authapi;
import br.com.fiap.authapi.security.JwtUtil;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class JwtServiceTest {

    // Testa geração e validação de token válido
    @Test
    void generateAndValidate_validToken() {
        JwtUtil jwtUtil = new JwtUtil("testtesttesttesttesttesttesttest", 60_000);
        String token = jwtUtil.generateToken("myuser");
        assertThat(token).isNotBlank();
        assertThat(jwtUtil.validateToken(token)).isTrue();
        assertThat(jwtUtil.extractUsername(token)).isEqualTo("myuser");
    }

    // Testa token expirado é rejeitado
    @Test
    void expiredToken_isInvalid() throws InterruptedException {
        // chave com tamanho adequado, expiração mínima
        JwtUtil jwtUtil = new JwtUtil("testtesttesttesttesttesttesttest", 1);
        String token = jwtUtil.generateToken("u");
        Thread.sleep(5);
        assertThat(jwtUtil.validateToken(token)).isFalse();
    }

    // Testa token inválido por assinatura/tamper
    @Test
    void tamperedToken_isInvalid() {
        JwtUtil jwtUtil = new JwtUtil("testtesttesttesttesttesttesttest", 60_000);
        String token = jwtUtil.generateToken("u");
        // alterar um caractere do token para invalidar assinatura
        String tampered = token.substring(0, token.length() - 2) + "aa";
        assertThat(jwtUtil.validateToken(tampered)).isFalse();
    }
}
