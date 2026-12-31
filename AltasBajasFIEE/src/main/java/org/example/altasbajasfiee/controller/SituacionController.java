package org.example.altasbajasfiee.controller;

import org.example.altasbajasfiee.dto.SituacionInscripcionDTO;
import org.example.altasbajasfiee.model.Periodo;
import org.example.altasbajasfiee.seguridad.UsuarioSesion;
import org.example.altasbajasfiee.service.BloqueService;
import org.example.altasbajasfiee.service.PeriodoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

//clase que recibe la peticion de react y llama a obtenerSituacion
@RestController //atiende peticiones web y devuelve json
@RequestMapping("/api")
public class SituacionController {

    @Autowired
    private BloqueService bloqueService;

    @Autowired
    private PeriodoService periodoService;

    //situacion del alumno que inicio sesion en el periodo activo
    @GetMapping("/alumnos/yo/situacion")
    public SituacionInscripcionDTO miSituacion(@AuthenticationPrincipal UsuarioSesion sesion) {
        Periodo periodo=periodoService.periodoActivo();
        //pide la situacion del alumno del token, en el periodo activo, con la hora del serivdor
        return bloqueService.obtenerSituacion(sesion.id(), periodo.getIdPeriodo(), periodoService.ahora());

    }


}
