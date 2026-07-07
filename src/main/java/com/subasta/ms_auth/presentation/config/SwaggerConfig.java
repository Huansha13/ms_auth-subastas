package com.subasta.ms_auth.presentation.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import io.swagger.v3.oas.models.servers.Server;

import java.util.List;

//https://mvnrepository.com/artifact/org.springdoc/springdoc-openapi-starter-webflux-ui/2.8.9
@Configuration
public class SwaggerConfig {

    // info -> Muestra como item en el combo
    @Bean
    GroupedOpenApi principalApi() {
        return GroupedOpenApi.builder()
                .group("principal")
                .pathsToMatch("/companies/**", "/users/**", "/auth/**")
                .build();
    }

    @Bean
    GroupedOpenApi complementoApi() {
        return GroupedOpenApi.builder()
                .group("complemento")
                .pathsToMatch("/countries/**", "/document-types/**")
                .build();
    }

    @Bean
    public OpenAPI customOpenAPI() {
        // INFO -> PARA PRUEBAS EN LOCAl
        Server localServer = new Server()
                .url("http://localhost:8080")
                .description("local");

        // INFO -> PARA PRUEBAS A TRAVEZ DE NGROK
        Server ngrokServer = new Server()
                .url("https://precise-peaceful-gnat.ngrok-free.app")
                .description("Ngrok tunnel");

        return new OpenAPI()
                .info(
                        new Info().title("MS ADMINISTRADOR EMPRESA")
                                .version("1.0")
                                .description("Documentación para EMPRESAS")
                )
                .servers(List.of(localServer, ngrokServer));
    }
}