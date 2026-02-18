package com.demo.challenge.intuit.config;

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
                        .title("Challenge Intuit / Yappa - ABM Clientes API")
                        .version("1.0.0")
                        .description("API REST para la gestión de clientes. " +
                                    "Incluye operaciones CRUD completas y búsqueda mediante stored procedure.")
                        .contact(new Contact()
                                .name("Intuit Challenge")
                                .email("support@intuit.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0.html")));
    }
}

