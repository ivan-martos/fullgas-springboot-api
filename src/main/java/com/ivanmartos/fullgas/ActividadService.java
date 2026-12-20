package com.ivanmartos.fullgas;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

@Service
public class ActividadService {

    private final ActividadRepository repository;

    public ActividadService(ActividadRepository repository){
        this.repository = repository;
    }
    public List<Actividad> listar(){
        return repository.findAll();
    }

    public Actividad buscar(Long id){
        return repository.findById(id)
                .orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Actividad no encontrada"));
    }

    public Actividad crear(Actividad actividad){
        return repository.save(actividad);
    }

    public Actividad modificar(Long id, Actividad datos){
        Actividad actividad = buscar(id);
        actividad. setTipo(datos.getTipo());
        actividad.setDistanciaKm(datos.getDistanciaKm());
        actividad.setDuracionMinutos(datos.getDuracionMinutos());
        actividad.setFecha(datos.getFecha());
        actividad.setNotas(datos.getNotas());
        return repository.save(actividad);
    }

    public void borrar(Long id){
        buscar(id);
        repository.deleteById(id);
    }
    public Estadisticas calcularEstadisticas(){
        List<Actividad> todas = repository.findAll();
        double totalKm = 0;
        double masLarga = 0;
        double kmBici = 0;
        double kmCaminata = 0;
        int totalMinutos = 0;
        for(Actividad  a : todas){
            totalKm+= a.getDistanciaKm();
            totalMinutos+= a.getDuracionMinutos();
            if(a.getDistanciaKm()> masLarga){
                masLarga = a.getDistanciaKm();
            }
            if(a.getTipo()== TipoActividad.BICI){
                kmBici += a.getDistanciaKm();
            }else{
                kmCaminata += a.getDistanciaKm();
            }
        }
        double velocidadMedia = 0;
        if(totalMinutos > 0){
            velocidadMedia = totalKm / (totalMinutos / 60.0);
        }

        return  new Estadisticas(todas.size(), redondear(totalKm) , masLarga,
                redondear(kmBici),redondear(kmCaminata), redondear(velocidadMedia));
    }

    private double redondear(double valor){
        return  Math.round(valor * 10) /10.0;
    }

    public List<Actividad> listarPorTipo(TipoActividad tipo) {
        return repository.findByTipo(tipo);
    }

    public List<Logro> calcularLogros(){
        List<Actividad>todas = repository.findAll();
        double totalKm = 0;
        double masLarga = 0;
        boolean hayBici = false;
        boolean hayCaminata = false;

        for(Actividad a: todas){
            totalKm += a.getDistanciaKm();
            if(a.getDistanciaKm() > masLarga){
                masLarga =  a.getDistanciaKm();
            }
            if(a.getTipo() == TipoActividad.BICI){
               hayBici = true;
            }else {
                hayCaminata = true;
            }
        }

        List<Logro> logros = new ArrayList<>();
        logros.add(new Logro("Primeros pasos", "Registra tu primera actividad", todas.size()>=1));
        logros.add(new Logro("Constante", "Registra 5 actividades", todas.size() >= 5));
        logros.add(new Logro("Centenario", "Acumula 100 km en total", totalKm >= 100));
        logros.add(new Logro("Ruta larga", "Haz una ruta de más de 50 km", masLarga > 50));
        logros.add(new Logro("Doble vida", "Sal en bici y también a caminar", hayBici && hayCaminata));
        logros.add(new Logro("Racha de 3 días", "Sal 3 días seguidos", calcularRachaMaxima(todas) >= 3));
        return logros;
    }

    private int calcularRachaMaxima(List<Actividad> actividades){
        TreeSet<LocalDate> dias = new TreeSet<>();
        for (Actividad a : actividades){
            dias.add(a.getFecha());
        }
        int maxima = 0;
        int actual = 0;
        LocalDate anterior = null;

        for (LocalDate dia : dias){
            if(anterior != null && dia.equals(anterior.plusDays(1))){
                actual++;
            }else{
                actual = 1 ;
            }
            if(actual > maxima){
                maxima = actual;
            }
            anterior = dia;
        }
        return maxima;
    }
}
