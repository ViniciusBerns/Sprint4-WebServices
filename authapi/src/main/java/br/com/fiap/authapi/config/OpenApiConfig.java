package br.com.fiap.authapi.config;

import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuração mínima do OpenAPI/Swagger (SpringDoc).
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI apiInfo() {
        return new OpenAPI()
                .info(new Info().title("Auth API").description("API de autenticação com JWT").version("v1"))
                .externalDocs(new ExternalDocumentation().description("Documentação"));
    }
}
