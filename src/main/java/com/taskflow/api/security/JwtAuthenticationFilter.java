package com.taskflow.api.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

// Sesión 5.1 - Consigna 1: filtro que lee el token JWT de cada petición y autentica al usuario
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtProvider jwtProvider;

    public JwtAuthenticationFilter(JwtProvider jwtProvider) {
        this.jwtProvider = jwtProvider;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        // 1. Extraer la cabecera HTTP Authorization
        String authHeader = request.getHeader("Authorization");

        // 2. Verificar que el texto comience con "Bearer "
        if (authHeader != null && authHeader.startsWith("Bearer ")) {

            // 3. Extraer el token (lo que va después de "Bearer ") y validarlo con JwtProvider
            String token = authHeader.substring(7);

            if (jwtProvider.validateToken(token)) {
                String username = jwtProvider.getUsernameFromToken(token);
                String role = jwtProvider.getRoleFromToken(token);

                // Sesión 5.1 - Roles: el rol del token se convierte en una autoridad de Spring ("ROLE_ADMIN", "ROLE_DEV"...)
                List<SimpleGrantedAuthority> authorities = role != null
                        ? List.of(new SimpleGrantedAuthority("ROLE_" + role))
                        : Collections.emptyList();

                // Cargar la autenticación en el SecurityContextHolder: desde aquí Spring sabe quién es el usuario y su rol
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(username, null, authorities);
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }

        // Siempre se continúa con el siguiente filtro de la cadena.
        // Si no hubo token válido, el usuario sigue sin autenticar y Spring responde 401 en las rutas protegidas.
        filterChain.doFilter(request, response);
    }
}
