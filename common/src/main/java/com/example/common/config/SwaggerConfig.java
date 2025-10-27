package com.example.common.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.List;

/**
 * Swagger/OpenAPI configuration
 * Enabled/Disabled based on environment (UAT/PROD)
 */
@Configuration
@ConditionalOnProperty(name = "springdoc.api-docs.enabled", havingValue = "true", matchIfMissing = false)
public class SwaggerConfig {

    @Value("${api.version:1.0.0}")
    private String apiVersion;

    @Value("${api.title:Multi-Module API}")
    private String apiTitle;

    @Value("${api.description:Comprehensive REST API with multiple modules}")
    private String apiDescription;

    @Value("${api.server.url:http://localhost:8080}")
    private String serverUrl;

    @Value("${api.server.description:Development Server}")
    private String serverDescription;

    /**
     * Configure OpenAPI with JWT security
     */
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(apiInfo())
                .servers(serverList())
                .addSecurityItem(new SecurityRequirement().addList("Bearer Authentication"))
                .components(new Components()
                        .addSecuritySchemes("Bearer Authentication", createAPIKeyScheme()));
    }

    /**
     * API Information
     */
    private Info apiInfo() {
        return new Info()
                .title(apiTitle)
                .description(apiDescription)
                .version(apiVersion)
                .contact(new Contact()
                        .name("API Support")
                        .email("support@example.com")
                        .url("https://www.example.com/support"))
                .license(new License()
                        .name("Apache 2.0")
                        .url("https://www.apache.org/licenses/LICENSE-2.0.html"));
    }

    /**
     * Server list configuration
     */
    private List<Server> serverList() {
        Server server = new Server();
        server.setUrl(serverUrl);
        server.setDescription(serverDescription);
        return Arrays.asList(server);
    }

    /**
     * JWT Security Scheme
     */
    private SecurityScheme createAPIKeyScheme() {
        return new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .bearerFormat("JWT")
                .scheme("bearer")
                .description("Enter JWT token obtained from /api/auth/login endpoint");
    }

    /**
     * Group API documentation by module - User Service
     */
    @Bean
    public GroupedOpenApi userServiceApi() {
        return GroupedOpenApi.builder()
                .group("1-user-service")
                .pathsToMatch("/api/user/**")
                .build();
    }

    /**
     * Group API documentation by module - Order Service
     */
    @Bean
    public GroupedOpenApi orderServiceApi() {
        return GroupedOpenApi.builder()
                .group("2-order-service")
                .pathsToMatch("/api/order/**")
                .build();
    }

    /**
     * Group API documentation by module - Payment Service
     */
    @Bean
    public GroupedOpenApi paymentServiceApi() {
        return GroupedOpenApi.builder()
                .group("3-payment-service")
                .pathsToMatch("/api/payment/**")
                .build();
    }

    /**
     * Authentication APIs
     */
    @Bean
    public GroupedOpenApi authApi() {
        return GroupedOpenApi.builder()
                .group("0-authentication")
                .pathsToMatch("/api/auth/**")
                .build();
    }

    /**
     * Webhook APIs
     */
    @Bean
    public GroupedOpenApi webhookApi() {
        return GroupedOpenApi.builder()
                .group("4-webhooks")
                .pathsToMatch("/api/webhook/**")
                .build();
    }

    /**
     * Graph APIs
     */
    @Bean
    public GroupedOpenApi graphApi() {
        return GroupedOpenApi.builder()
                .group("5-graph-api")
                .pathsToMatch("/api/graph/**")
                .build();
    }

    /**
     * All APIs together
     */
    @Bean
    public GroupedOpenApi allApis() {
        return GroupedOpenApi.builder()
                .group("all-apis")
                .pathsToMatch("/api/**")
                .build();
    }
}