package com.ivanmartos.fullgas;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Clase especicifica para cargar datos en el arranque
 * @Componente le dice  que cree los datos al arrancar
 * metodo run es obligatrio por implementar abstract CommandLineRuner y lo ejecuta al arrancar
 * si ya hay datos creados no hace nada,
 * guarda cada actividad con  crear
 */
//@Component
public class CargaDatos implements CommandLineRunner {

    private final ActividadRepository repository;

    public CargaDatos(ActividadRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }
        repository.save(crear(TipoActividad.BICI, 45.2, 140, "2026-12-12", "Vía verde"));
        repository.save(crear(TipoActividad.CAMINATA, 3.5, 50, "2026-12-14", "Parque"));
        repository.save(crear(TipoActividad.BICI, 18.0, 55, "2026-12-15", "Tras clase"));
        repository.save(crear(TipoActividad.CAMINATA, 12.8, 260, "2026-12-17", "Mirador"));
        repository.save(crear(TipoActividad.BICI, 62.4, 195, "2026-12-19", "Ruta larga"));
    }

    private Actividad crear(TipoActividad tipo, double km, int minutos, String fecha, String notas) {
        Actividad a = new Actividad();
        a.setTipo(tipo);
        a.setDistanciaKm(km);
        a.setDuracionMinutos(minutos);
        a.setFecha(LocalDate.parse(fecha));
        a.setNotas(notas);
        return a;
    }
}
