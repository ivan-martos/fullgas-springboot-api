package com.ivanmartos.fullgas;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Controlador REST para la gestión de actividades deportivas.
 * Expone los endpoints bajo la ruta base /api/actividades.
 */
@RestController
@RequestMapping("/api/actividades")

public class ActividadController {

    private final  ActividadService service;

    public ActividadController(ActividadService service) {
        this.service = service;

    }

    /**
     * Obtiene el listado completo de actividades registradas.
     *
     * @return Lista de todas las actividades en base de datos.
     */
    @GetMapping
    public List<Actividad> listar(@RequestParam(required = false) TipoActividad tipo) {
        if (tipo == null) {
            return service.listar();
        }
        return service.listarPorTipo(tipo);
    }

    /**
     * Registra una nueva actividad a partir de los datos enviados en el cuerpo de la petición.
     *
     * @param actividad Datos de la actividad en formato JSON.
     * @return La actividad guardada con su ID generado.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Actividad crear(@Valid @RequestBody Actividad actividad) {

        return service.crear(actividad);
    }

    /**
     * Busca una actividad concreta por su identificador.
     *
     * @param id Identificador de la actividad, indicado en la ruta.
     * @return La actividad encontrada.
     * @throws ResponseStatusException con código 404 si no existe ninguna actividad con ese id.
     */
    @GetMapping("/{id}")
    public Actividad buscar(@PathVariable Long id) {
        return service.buscar(id);
    }
    /**
     * Actualiza todos los datos de una actividad existente.
     *
     * @param id    Identificador de la actividad a modificar.
     * @param datos Nuevos datos de la actividad en formato JSON.
     * @return La actividad con los datos actualizados.
     * @throws ResponseStatusException con código 404 si no existe ninguna actividad con ese id.
     */
    @PutMapping("/{id}")
    public Actividad modificar(@PathVariable Long id, @Valid @RequestBody Actividad datos) {
        return service.modificar(id, datos);
    }
    /**
     * Elimina una actividad por su identificador.
     * No devuelve contenido: responde con código 204 si se borra correctamente.
     *
     * @param id Identificador de la actividad a eliminar.
     * @throws ResponseStatusException con código 404 si no existe ninguna actividad con ese id.
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void borrar(@PathVariable Long id) {

        service.borrar(id);
    }

    /**
     * Devuelve las estadísticas llamnando a Estadisticas
     */
    @GetMapping("/estadisticas")
    public Estadisticas obtenerEstadisticas(){
        return service.calcularEstadisticas();
    }

    @GetMapping("/logros")
    public  List<Logro> obtenerLogros(){
        return service.calcularLogros();
    }
}