package com.zafiro.api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;

import java.util.List;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

@Configuration
public class OpenApiConfig {

        @Value("${API_PORT:8085}") // Lee el puerto de tu .env, por defecto 8085
        private String apiPort;

        @Bean
        public OpenAPI zafiroOpenApi() {
                Server devServer = new Server();
                devServer.setUrl("http://localhost:" + apiPort);
                devServer.setDescription("Servidor de Desarrollo");

                Contact contact = new Contact();
                contact.setName("Juan Pablo Flores Díaz");
                contact.setEmail("pablojuanfd@gmail.com");

                License license = new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT");

                Info info = new Info()
                                .title("Zafiro API")
                                .version("1.0.0")
                                .contact(contact)
                                .description("API REST de practica para la entrevista de trabajo en Industrias Zafiro. "
                                                +
                                                "Incluye gestión de productos, clientes, ordenes, usuarios, " +
                                                "detalles de ordenes, seguridad, vistas con Thymeleaf, " +
                                                "y más.")
                                .license(license);

                return new OpenAPI()
                                .info(info)
                                .servers(List.of(devServer))
                                .components(new Components()
                                                .addSecuritySchemes("bearer-key",
                                                                new SecurityScheme()
                                                                                .type(SecurityScheme.Type.HTTP)
                                                                                .scheme("bearer")
                                                                                .bearerFormat("JWT")
                                                                                .in(SecurityScheme.In.HEADER)
                                                                                .name("Authorization")))
                                .addSecurityItem(new SecurityRequirement().addList("bearer-key"));
        }
}
