package com.dmaia.software.employeeapi.config;

import io.swagger.v3.core.util.Yaml;
import io.swagger.v3.oas.models.OpenAPI;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;

@Configuration(proxyBeanMethods = false)
public class OpenApiConfig {

    @Bean
    OpenAPI employeeOpenApi() throws IOException {
        var contract = new ClassPathResource("swagger/API-MS-REGISTRATION-OF-EMPLOYEE.yml");
        try (var input = contract.getInputStream()) {
            return Yaml.mapper().readValue(input, OpenAPI.class);
        }
    }
}
