package com.taskflow.api.config;

import com.taskflow.api.security.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.time.LocalDateTime;
import java.util.List;

// Sesión 5.1 - Consigna 2: cadena de filtros de seguridad sin estado (Stateless)
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;

    // Sesión 5.2 - Paso 2: orígenes permitidos leídos dinámicamente de application.yaml (Consigna 1)
    @Value("${taskflow.security.cors.allowed-origins}")
    private List<String> allowedOrigins;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthFilter) {
        this.jwtAuthFilter = jwtAuthFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                // Sesión 5.2: activar CORS con la configuración del bean corsConfigurationSource()
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                // Deshabilitar CSRF: una API REST con JWT no usa cookies de sesión
                .csrf(csrf -> csrf.disable())
                // Política STATELESS: no se crean sesiones ni JSESSIONID; cada petición trae su token
                .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Libre acceso: login/registro y la documentación de Swagger
                        .requestMatchers("/api/v1/auth/**", "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                        // Sesión 5.1 - Roles: cualquier otra ruta exige estar autenticado con rol ADMIN o DEV.
                        // Un USER autenticado recibe 403 Forbidden.
                        .anyRequest().hasAnyRole("ADMIN", "DEV"))
                // Sin token válido -> 401 Unauthorized con el mismo formato JSON de ErrorResponseDTO
                // (sin esto, Spring Security respondería 403 y la consigna 3 pide 401)
                .exceptionHandling(ex -> ex.authenticationEntryPoint((request, response, authException) -> {
                    response.setStatus(401);
                    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                    response.setCharacterEncoding("UTF-8");
                    response.getWriter().write("{\"status\": 401, \"error\": \"No Autorizado\", "
                            + "\"message\": \"Debe enviar un token JWT válido en el encabezado Authorization: Bearer <token>.\", "
                            + "\"path\": \"" + request.getRequestURI() + "\", "
                            + "\"timestamp\": \"" + LocalDateTime.now() + "\"}");
                })
                // Sesión 5.1 - Roles: con token válido pero sin rol ADMIN o DEV -> 403 Forbidden
                .accessDeniedHandler((request, response, accessDeniedException) -> {
                    response.setStatus(403);
                    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                    response.setCharacterEncoding("UTF-8");
                    response.getWriter().write("{\"status\": 403, \"error\": \"Acceso Denegado\", "
                            + "\"message\": \"Su rol no tiene permiso para acceder a este recurso. Solo ADMIN o DEV.\", "
                            + "\"path\": \"" + request.getRequestURI() + "\", "
                            + "\"timestamp\": \"" + LocalDateTime.now() + "\"}");
                }))
                // Registrar nuestro filtro JWT antes del UsernamePasswordAuthenticationFilter
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    // Sesión 5.2 - Paso 2: política CORS global
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        // Solo estos orígenes reciben Access-Control-Allow-Origin (Consigna 3: cualquier otro queda bloqueado).
        // Sesión 6.1: se usa setAllowedOriginPatterns para aceptar comodines como "https://*.render.com"
        // (setAllowedOrigins solo acepta orígenes exactos y no se puede combinar "*" con allowCredentials).
        configuration.setAllowedOriginPatterns(allowedOrigins);
        // Métodos HTTP permitidos desde otro origen (OPTIONS es el de la petición preflight)
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        // Cabeceras que el frontend puede enviar
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type", "X-Requested-With"));
        // Cabeceras de la respuesta que el frontend puede leer con JavaScript
        configuration.setExposedHeaders(List.of("Authorization", "Location"));
        // Permite enviar credenciales (por eso no se puede usar "*" como origen)
        configuration.setAllowCredentials(true);
        // El navegador guarda la respuesta del preflight 3600 segundos (1 hora)
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
