package com.inventario.api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API REST InventarioDB (Punto de Venta e Inventarios)")
                        .version("1.0.0")
                        .description("Servicio Web RESTful desarrollado con Java 17, Spring Boot y Spring Data JPA para la gestión de productos, inventarios, compras y ventas.")
                        .contact(new Contact()
                                .name("Profesor / Proyecto de Clase")
                                .email("docencia@inventario.edu"))
                        .license(new License().name("Apache 2.0").url("https://spring.io")));
    }
}
