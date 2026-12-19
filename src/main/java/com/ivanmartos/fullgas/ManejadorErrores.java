package com.ivanmartos.fullgas;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class ManejadorErrores {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String , String> Validacion(MethodArgumentNotValidException e){
        Map<String , String> errores = new HashMap<>();
        e.getBindingResult().getFieldErrors()
                .forEach(f-> errores.put(f.getField(), f.getDefaultMessage()));
        return errores;
    }

}

