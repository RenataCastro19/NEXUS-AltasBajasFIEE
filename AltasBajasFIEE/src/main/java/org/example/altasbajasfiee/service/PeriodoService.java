package org.example.altasbajasfiee.service;

import org.example.altasbajasfiee.exception.ReglaNegocioException;
import org.example.altasbajasfiee.model.Periodo;
import org.example.altasbajasfiee.repository.PeriodoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;


@Service
public class PeriodoService {

    //zona horaria de mexico
    private static final ZoneId ZONA = ZoneId.of("America/Mexico_City");

    @Autowired
    private PeriodoRepository periodoRepository;
    //lee el momento de prueba del application propertis, si no hay anda queda vacio
    @Value("${nexus.momento-prueba:}")
    private String momentoPrueba;

    //regresa el periodo activo o lanza error si la secretaría no ha activaod ninguno
    @Transactional(readOnly = true)
    public Periodo periodoActivo(){
        //busca periodo activo y si no hay lanza excepcion
        return periodoRepository.findByActivoTrue().orElseThrow(() -> new ReglaNegocioException("No hay un periodo activo. Avisa a la secretaría."));
    }

    //regresa la fecha y hora actual del sistema
    public LocalDateTime ahora(){
        //si el momento pruba es null o esta en balnco, regresa la hora real de mex
        if(momentoPrueba == null || momentoPrueba.isBlank()){
            return LocalDateTime.now(ZONA);
        }
        //convierte el texto a fecha y hora
        return LocalDateTime.parse(momentoPrueba);
    }






}
