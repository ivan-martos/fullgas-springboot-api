package com.ivanmartos.fullgas;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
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
}
