package org.example.altasbajasfiee.exception;


import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

//RECIBE LOS ERRORE Y DECIDE QUE SE LE CONTESTA A REACT
@RestControllerAdvice //clase que maneja los errores de todos los controladores y hace que lo que devulve sea en JSON
public class ManejadorExcepciones {

    //ExceptionHandler hace que el metodo atienda un tipo concreto de excepciones
    @ExceptionHandler(ReglaNegocioException.class)
    public ResponseEntity<Map<String, String>> handleReglaNegocioException(ReglaNegocioException e) {
        //badReques es quein lanza el error 400
        return ResponseEntity.badRequest().body(Map.of("mensaje", e.getMessage()));

    }


}
