package com.ivanmartos.fullgas;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;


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
}
