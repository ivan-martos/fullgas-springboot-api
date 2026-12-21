package com.ivanmartos.fullgas;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;


import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
class ActividadServiceTest {

    @Mock
    private ActividadRepository repository;

    @InjectMocks
    private ActividadService service;

    @Test
    void calculaEstadisticasDeUnUsuario() {
        Usuario usuario = new Usuario();
        when(repository.findByUsuario(usuario)).thenReturn(List.of(
                actividad(TipoActividad.BICI, 30, 90, "2026-12-19"),
                actividad(TipoActividad.CAMINATA, 8.5, 120, "2026-12-18")));

        Estadisticas e = service.calcularEstadisticas(usuario);

        assertEquals(2, e.totalActividades());
        assertEquals(38.5, e.totalKm(), 0.01);
        assertEquals(30.0, e.rutaMasLargaKm(), 0.01);
        assertEquals(30.0, e.kmBici(), 0.01);
        assertEquals(8.5, e.kmCaminata(), 0.01);
        assertEquals(11.0, e.velocidadMediaKmh(), 0.01);
    }

    private Actividad actividad(TipoActividad tipo, double km, int minutos, String fecha) {
        Actividad a = new Actividad();
        a.setTipo(tipo);
        a.setDistanciaKm(km);
        a.setDuracionMinutos(minutos);
        a.setFecha(LocalDate.parse(fecha));
        return a;
    }

    @Test
    void detectaRachaDeTresDias() {
        Usuario usuario = new Usuario();
        when(repository.findByUsuario(usuario)).thenReturn(List.of(
                actividad(TipoActividad.BICI, 10, 30, "2026-12-17"),
                actividad(TipoActividad.BICI, 10, 30, "2026-12-15"),
                actividad(TipoActividad.CAMINATA, 5, 60, "2026-12-16")));

        List<Logro> logros = service.calcularLogros(usuario);

        Logro racha = logros.stream()
                .filter(l -> l.nombre().equals("Racha de 3 días"))
                .findFirst()
                .get();
        assertTrue(racha.desbloqueado());
    }

    @Test
    void noDetectaRachaSiHayHuecos() {
        Usuario usuario = new Usuario();
        when(repository.findByUsuario(usuario)).thenReturn(List.of(
                actividad(TipoActividad.BICI, 10, 30, "2026-12-12"),
                actividad(TipoActividad.BICI, 10, 30, "2026-12-14"),
                actividad(TipoActividad.CAMINATA, 5, 60, "2026-12-17")));

        List<Logro> logros = service.calcularLogros(usuario);

        Logro racha = logros.stream()
                .filter(l -> l.nombre().equals("Racha de 3 días"))
                .findFirst()
                .get();
        assertFalse(racha.desbloqueado());
    }

    @Test
    @DisplayName("Estadísticas a cero si no hay actividades")
    void estadisticasVacias(){
        Usuario usuario = new Usuario();
        when(repository.findByUsuario(usuario)).thenReturn(List.of());

        Estadisticas e =  service.calcularEstadisticas(usuario);

        assertEquals(0, e.totalActividades());
        assertEquals(0.0, e.totalKm(), 0.01);
        assertEquals(0.0, e.rutaMasLargaKm(),0.01);
        assertEquals(0.0, e.velocidadMediaKmh(), 0.01);
    }

    @Test
    @DisplayName("logros bloqueados si usuario no tiene actividades")
    void logrosSinActividades(){
        Usuario usuario = new Usuario();
        when(repository.findByUsuario(usuario)).thenReturn(List.of());

        List<Logro> logros = service.calcularLogros(usuario);
        assertTrue(logros.stream().noneMatch(Logro::desbloqueado));
    }


}
