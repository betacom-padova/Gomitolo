package com.gomitolo.be.configurations;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;

// defines the bearerAuth schema and the Authorize button in swagger
// @SecurityRequirement documents protected endpoints (deosn't apply auth directly)

@Configuration
public class OpenApiConfig {

    private static final String SECURITY_SCHEME_NAME = "bearerAuth";

    @Bean
    OpenAPI gomitoloOpenAPI() {

        return new OpenAPI()

                // General API information
                .info(new Info()
                        .title("Gomitolo API")
                        .description("REST API for Gomitolo")
                        .version("1.0"))

                // Configure JWT Bearer authentication
                .components(new Components()
                        .addSecuritySchemes(
                                SECURITY_SCHEME_NAME,
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                        ));
    }
}