package org.example.altasbajasfiee.controller;


import org.example.altasbajasfiee.dto.SolicitudAltaDTO;
import org.example.altasbajasfiee.dto.SolicitudDetalleDTO;
import org.example.altasbajasfiee.seguridad.UsuarioSesion;
import org.example.altasbajasfiee.service.SolicitudAltaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class SolicitudController {

    @Autowired
    private SolicitudAltaService solicitudAltaService;

    //SOLICITAR UN ALTA
    //atiene las peticiones POST - cuando se envian datos apra crear algo
    @PostMapping("/alumnos/yo/solicitudes")
    //IMPORTANTE
    // @AuthenticationPrincipal: Spring entrega el UsuarioSesion que el FiltroJwt sacó del token
    public SolicitudDetalleDTO solicitar(@AuthenticationPrincipal UsuarioSesion sesion,
                                         //el @RequestBody convierte el json del cuerpo de la peticion en un DTO de solcicitudAlts
                                         @RequestBody SolicitudAltaDTO cuerpo){
        //sesion.id() es el IdAlumno de quien inicio sesion y nadie lo puede cambiar sin romper la firma del token
        return solicitudAltaService.solicitarAlta(sesion.id(), cuerpo.getIdGrupo());
    }

    //VER MIS SOLICITUDES
    //Atiende las peticiones get de la misma ruta pero con otro metodo http
    @GetMapping("/alumnos/yo/solicitudes")
    public List<SolicitudDetalleDTO> misSolicitudes(@AuthenticationPrincipal UsuarioSesion sesion){
        //se piden las solis del alumno que viene en el token
        return solicitudAltaService.misSolicitudes(sesion.id());
    }


}
