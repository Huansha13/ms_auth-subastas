package com.subasta.ms_auth;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// info -> ngrok http --url=precise-peaceful-gnat.ngrok-free.app 8080

// info -> SWAGGER / NGROK -> https://precise-peaceful-gnat.ngrok-free.app/swagger-ui/index.html#/Company/deleteCompany

@OpenAPIDefinition
@SpringBootApplication
public class MsAuthApplication {

    public static void main(String[] args) {
        SpringApplication.run(MsAuthApplication.class, args);
    }
}
