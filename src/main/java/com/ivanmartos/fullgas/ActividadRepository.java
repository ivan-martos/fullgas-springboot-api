package com.ivanmartos.fullgas;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ActividadRepository   extends JpaRepository<Actividad, Long> {
    List<Actividad> findByTipo(TipoActividad tipo);

    List<Actividad> findByUsuario(Usuario usuario);

    List<Actividad> findByUsuarioAndTipo(Usuario usuario, TipoActividad tipo);

    Optional<Actividad> findByIdAndUsuario(Long id, Usuario usuario);
}
