package com.logolling.logolling_api.security;

import com.logolling.logolling_api.entity.Usuarios;
import com.logolling.logolling_api.repository.UsuariosRepository;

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
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UsuariosRepository usuariosRepository;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            UsuariosRepository usuariosRepository) {

        this.jwtService = jwtService;
        this.usuariosRepository = usuariosRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        // Obtenemos la cabecera Authorization
        String authHeader = request.getHeader("Authorization");


        // Si no hay token Bearer, continuamos sin autenticar
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // Extraemos el token
        String token = authHeader.substring(7);

        // Comprobamos si el token es válido
        if (jwtService.esTokenValido(token)
                && SecurityContextHolder.getContext().getAuthentication() == null) {

            // Recuperamos el ID del usuario desde el JWT
            Long idUsuario = jwtService.obtenerIdUsuario(token);

            // Buscamos al usuario en MySQL
            Usuarios usuario = usuariosRepository.findById(idUsuario)
                    .orElse(null);

            // Solo autenticamos usuarios existentes y activos
            if (usuario != null && usuario.isActivo()) {

                // Asignamos el rol correspondiente
                String rol = usuario.isEsAdmin()
                        ? "ROLE_ADMIN"
                        : "ROLE_USER";

                // Creamos la autenticación de Spring Security
                UsernamePasswordAuthenticationToken autenticacion =
                        new UsernamePasswordAuthenticationToken(
                                usuario,
                                null,
                                List.of(new SimpleGrantedAuthority(rol))
                        );

                // Añadimos los detalles de la petición
                autenticacion.setDetails(
                        new WebAuthenticationDetailsSource()
                                .buildDetails(request)
                );

                // Guardamos la autenticación en el contexto de seguridad
                SecurityContextHolder.getContext()
                        .setAuthentication(autenticacion);
            }
        }

        // Continuamos con el resto de filtros
        filterChain.doFilter(request, response);
    }
}