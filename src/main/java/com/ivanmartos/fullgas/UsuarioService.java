package com.ivanmartos.fullgas;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UsuarioService {

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UsuarioService(UsuarioRepository repository, PasswordEncoder passwordEncoder,JwtService jwtService) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public UsuarioRespuesta registrar(RegistroRequest datos) {
        if (repository.existsByEmail(datos.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un usuario con ese email");
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(datos.nombre());
        usuario.setEmail(datos.email());
        usuario.setPassword(passwordEncoder.encode(datos.password()));
        usuario.setRol(Rol.USUARIO);

        Usuario guardado = repository.save(usuario);
        return new UsuarioRespuesta(guardado.getId(), guardado.getNombre(), guardado.getEmail(), guardado.getRol());
    }

    public LoginResponse login(LoginRequest datos) {
        Usuario usuario = repository.findByEmail(datos.email())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email o contraseña incorrectos"));

        if (!passwordEncoder.matches(datos.password(), usuario.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email o contraseña incorrectos");
        }

        return new LoginResponse(jwtService.generarToken(usuario),
                new UsuarioRespuesta(usuario.getId(), usuario.getNombre(), usuario.getEmail(), usuario.getRol()));
    }


}