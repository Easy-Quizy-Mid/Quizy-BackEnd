package io.donghun.quizy.common.security;

import io.donghun.quizy.user.constants.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsUtils;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Value("${custom.baseUrl}")
    public String BASE_URL;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> cors.configurationSource(request -> {
                    return null;
                }))
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/h2-console/**",
                                "/swagger-ui/**",
                                "/v1/api-docs/**").permitAll()

                        .requestMatchers(CorsUtils::isPreFlightRequest).permitAll()

                        .requestMatchers(HttpMethod.POST, EndPoints.POST_ANONYMOUS).anonymous()

                        .requestMatchers(HttpMethod.GET, EndPoints.GET_PUBLIC).permitAll()
                        .requestMatchers(HttpMethod.POST, EndPoints.POST_PUBLIC).permitAll()

                        .requestMatchers(HttpMethod.GET, EndPoints.GET_AUTHENTICATED).authenticated()

                        .requestMatchers(HttpMethod.POST, EndPoints.POST_AUTHENTICATED).authenticated()

                        .requestMatchers(HttpMethod.GET, EndPoints.GET_ADMIN_AUTHENTICATED).hasAnyRole(Role.ADMIN.name())
                        .requestMatchers(HttpMethod.POST, EndPoints.POST_ADMIN_AUTHENTICATED).hasAnyRole(Role.ADMIN.name())

                        .anyRequest().denyAll()
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/api/**")
                        .allowedOrigins(BASE_URL, "http://localhost:8080")
                        .allowedMethods("*")
                        .allowedHeaders("*")
                        .allowCredentials(true)
                        .exposedHeaders("Authorization")
                        .maxAge(3600);
            }
        };
    }


    public static class EndPoints {

        public static final String[] POST_ANONYMOUS = {
                "/api/v1/auth/login",
                "/api/v1/users/register"
        };

        public static final String[] GET_PUBLIC = {
                "/api/v1/rankings"
        };

        public static final String[] POST_PUBLIC = {
                "/api/v1/auth/refresh"
        };

        public static final String[] GET_AUTHENTICATED = {
                "/api/v1/users/me",
                "/api/v1/quizzes/wrong-answers"
        };

        public static final String[] POST_AUTHENTICATED = {
                "/api/v1/auth/logout",
                "/api/v1/quizzes/generate",
                "/api/v1/quizzes/submit"
        };

        public static final String[] GET_ADMIN_AUTHENTICATED = { "/api/v1/admin/**" };
        public static final String[] POST_ADMIN_AUTHENTICATED = { "/api/v1/admin/**" };
    }
}
