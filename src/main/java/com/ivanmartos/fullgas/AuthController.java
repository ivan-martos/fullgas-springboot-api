package com.ivanmartos.fullgas;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UsuarioService service;

    public AuthController(UsuarioService service) {
        this.service = service;
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioRespuesta registro(@Valid @RequestBody RegistroRequest datos) {
        return service.registrar(datos);
    }

    @PostMapping("/login")
    public UsuarioRespuesta login(@Valid @RequestBody LoginRequest datos) {
        return  service.login(datos);
    }
}