package com.petsalud.backendpetsalud.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.security.SecurityScheme;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI petsaludOpenAPI() {

        return new OpenAPI()

                .info(new Info()
                        .title("PETSALUD - API REST")
                        .version("1.0.0")
                        .description(
                                "API REST para la gestion integral de "
                                        + "la clinica veterinaria PETSALUD. "
                                        + "Documentacion mediante OpenAPI y "
                                        + "navegabilidad mediante HATEOAS.")
                        .contact(new Contact()
                                .name("Patricio Munoz")))

                .components(new Components()
                        .addSecuritySchemes(
                                "basicAuth",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("basic")));
    }
}