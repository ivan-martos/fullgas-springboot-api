package com.ivanmartos.fullgas;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ActividadRepository   extends JpaRepository<Actividad, Long> {
    List<Actividad> findByTipo(TipoActividad tipo);
}
