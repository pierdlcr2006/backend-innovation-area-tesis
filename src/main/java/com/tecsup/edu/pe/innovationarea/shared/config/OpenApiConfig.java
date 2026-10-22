package com.tecsup.edu.pe.innovationarea.shared.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    private static final String BEARER_AUTH = "bearerAuth";

    @Bean
    public OpenAPI innovationAreaOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("TECSUP Innovation Area API")
                        .description("Enterprise backend API for Auth & Access Management, User Management, Innovation Projects, Teams & Collaboration, Events Management, Project Applications and Application Intelligence.")
                        .version("v1")
                        .contact(new Contact()
                                .name("TECSUP Innovation Area")
                                .email("innovation@tecsup.edu.pe"))
                        .license(new License()
                                .name("Internal Use")))
                .servers(List.of(new Server()
                        .url("/api")
                        .description("Application context path")))
                .components(new Components()
                        .addSecuritySchemes(BEARER_AUTH, new SecurityScheme()
                                .name(BEARER_AUTH)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList(BEARER_AUTH));
    }

    @Bean
    public GroupedOpenApi authApiGroup() {
        return GroupedOpenApi.builder()
                .group("auth-access-management")
                .displayName("Auth & Access Management")
                .pathsToMatch("/v1/auth/**", "/v1/access/**")
                .build();
    }

    @Bean
    public GroupedOpenApi userManagementApiGroup() {
        return GroupedOpenApi.builder()
                .group("user-management")
                .displayName("Gestión de usuarios")
                .pathsToMatch("/v1/users", "/v1/users/**")
                .build();
    }

    @Bean
    public GroupedOpenApi projectsApiGroup() {
        return GroupedOpenApi.builder()
                .group("innovation-projects")
                .displayName("Proyectos de innovación")
                .pathsToMatch("/v1/projects", "/v1/projects/**", "/v1/mentors/me/**", "/v1/rubrics/**")
                .build();
    }

    @Bean
    public GroupedOpenApi reportsApiGroup() {
        return GroupedOpenApi.builder()
                .group("reports-indicators")
                .displayName("Reportes e indicadores")
                .pathsToMatch("/v1/reports", "/v1/reports/**")
                .build();
    }

    @Bean
    public GroupedOpenApi notificationsApiGroup() {
        return GroupedOpenApi.builder()
                .group("notifications")
                .displayName("Notificaciones")
                .pathsToMatch("/v1/notifications", "/v1/notifications/**")
                .build();
    }

    @Bean
    public GroupedOpenApi teamsApiGroup() {
        return GroupedOpenApi.builder()
                .group("teams-collaboration")
                .displayName("Teams & Collaboration")
                .pathsToMatch("/v1/teams", "/v1/teams/**")
                .build();
    }

    @Bean
    public GroupedOpenApi eventsApiGroup() {
        return GroupedOpenApi.builder()
                .group("events-management")
                .displayName("Events Management")
                .pathsToMatch("/v1/events", "/v1/events/**", "/v1/event-editions", "/v1/event-editions/**")
                .build();
    }

    @Bean
    public GroupedOpenApi projectApplicationsApiGroup() {
        return GroupedOpenApi.builder()
                .group("project-applications")
                .displayName("Postulaciones")
                .pathsToMatch(
                        "/v1/applications",
                        "/v1/applications/**",
                        "/v1/event-editions/{editionId}/applications",
                        "/v1/event-editions/{editionId}/applications/**"
                )
                .build();
    }

    @Bean
    public GroupedOpenApi applicationIntelligenceApiGroup() {
        return GroupedOpenApi.builder()
                .group("application-intelligence")
                .displayName("Application Intelligence")
                .pathsToMatch("/v1/intelligence", "/v1/intelligence/**")
                .build();
    }
}
