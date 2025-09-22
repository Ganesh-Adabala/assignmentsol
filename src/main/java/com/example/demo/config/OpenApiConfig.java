package com.example.demo.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Restaurant Menu API")
                        .description("A comprehensive REST API for managing restaurant menu items. " +
                                "This API allows you to create, read, update, and delete menu items with " +
                                "proper validation and error handling.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Restaurant Team")
                                .email("support@restaurant.com")
                                .url("https://restaurant.com"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8080")
                                .description("Development server"),
                        new Server()
                                .url("https://api.restaurant.com")
                                .description("Production server")));
    }
}