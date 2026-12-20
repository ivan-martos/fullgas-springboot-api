package com.ivanmartos.fullgas;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/actividades")
public class ActividadController {

    private final ActividadService service;

    public ActividadController(ActividadService service) {
        this.service = service;
    }

    @GetMapping
    public List<Actividad> listar(@RequestParam(required = false) TipoActividad tipo,
                                  @AuthenticationPrincipal Usuario usuario) {
        if (tipo == null) {
            return service.listar(usuario);
        }
        return service.listarPorTipo(usuario, tipo);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Actividad crear(@Valid @RequestBody Actividad actividad,
                           @AuthenticationPrincipal Usuario usuario) {
        return service.crear(actividad, usuario);
    }

    @GetMapping("/estadisticas")
    public Estadisticas obtenerEstadisticas(@AuthenticationPrincipal Usuario usuario) {
        return service.calcularEstadisticas(usuario);
    }

    @GetMapping("/logros")
    public List<Logro> obtenerLogros(@AuthenticationPrincipal Usuario usuario) {
        return service.calcularLogros(usuario);
    }

    @GetMapping("/{id}")
    public Actividad buscar(@PathVariable Long id, @AuthenticationPrincipal Usuario usuario) {
        return service.buscar(id, usuario);
    }

    @PutMapping("/{id}")
    public Actividad modificar(@PathVariable Long id, @Valid @RequestBody Actividad datos,
                               @AuthenticationPrincipal Usuario usuario) {
        return service.modificar(id, datos, usuario);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void borrar(@PathVariable Long id, @AuthenticationPrincipal Usuario usuario) {
        service.borrar(id, usuario);
    }
}