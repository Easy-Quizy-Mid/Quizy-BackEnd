package io.donghun.quizy.common.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Quizy Application",
                version = "1.0.0",
                description = "Quizy AI 기반 퀴즈융합 서비스 백엔드 API 명세서"
        )
)
public class SwaggerConfig {
    SecurityScheme securityScheme = new SecurityScheme()
            .type(SecurityScheme.Type.HTTP)
            .scheme("bearer")
            .bearerFormat("JWT");

    SecurityRequirement securityRequirement = new SecurityRequirement().addList("bearerAuth");

    @Bean
    public OpenAPI openAPI(){
        return new OpenAPI()
                .components(
                        new Components().addSecuritySchemes("bearerAuth", securityScheme)
                ).addSecurityItem(securityRequirement);
    }


    @Bean
    public GroupedOpenApi authAndUserApi(){
        return GroupedOpenApi.builder()
                .pathsToMatch("/api/v1/auth/**", "/api/v1/users/**")
                .group("1. Auth & User API")
                .build();
    }


    @Bean
    public GroupedOpenApi quizApi(){
        return GroupedOpenApi.builder()
                .pathsToMatch("/api/v1/quizzes/**")
                .group("2. Quiz API")
                .build();
    }


    @Bean
    public GroupedOpenApi rankingApi(){
        return GroupedOpenApi.builder()
                .pathsToMatch("/api/v1/rankings/**", "/api/v1/rankings")
                .group("3. Ranking API")
                .build();
    }


    @Bean
    public GroupedOpenApi adminApi(){
        return GroupedOpenApi.builder()
                .pathsToMatch("/api/v1/admin/**")
                .group("4. Admin API")
                .build();
    }
}
