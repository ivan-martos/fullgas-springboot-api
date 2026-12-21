package com.ivanmartos.fullgas;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtFiltro extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UsuarioRepository repository;

    public JwtFiltro(JwtService jwtService, UsuarioRepository repository) {
        this.jwtService = jwtService;
        this.repository = repository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String cabecera = request.getHeader("Authorization");

        if (cabecera != null && cabecera.startsWith("Bearer ")) {
            String token = cabecera.substring(7);
            if (jwtService.esValido(token)) {
                String email = jwtService.extraerEmail(token);
                repository.findByEmail(email).ifPresent(usuario -> {
                    var autoridad = new SimpleGrantedAuthority("ROLE_" + usuario.getRol().name());
                    var autenticacion = new UsernamePasswordAuthenticationToken(usuario, null, List.of(autoridad));
                    SecurityContextHolder.getContext().setAuthentication(autenticacion);
                });
            }
        }
        chain.doFilter(request, response);
    }
}