package org.example.altasbajasfiee.controller;
//--------------- checar esta

import org.example.altasbajasfiee.dto.SolicitudAltaDTO;
import org.example.altasbajasfiee.dto.SolicitudDetalleDTO;
import org.example.altasbajasfiee.service.SolicitudAltaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api")
public class SolicitudController {

    @Autowired
    private SolicitudAltaService solicitudAltaService;

    //SOLICITAR UN ALTA
    //atiene las peticiones POST - cuando se envian datos apra crear algo
    @PostMapping("/alumnos/{idAlumno}/solicitudes")

    public SolicitudDetalleDTO solicitar(@PathVariable Integer idAlumno, @RequestBody SolicitudAltaDTO cuerpo, @RequestParam(required =false) @DateTimeFormat(iso= DateTimeFormat.ISO.DATE_TIME) LocalDateTime momento){
        return solicitudAltaService.solicitarAlta(idAlumno, cuerpo.getIdGrupo(), momento);
    }

    //VER MIS SOLICITUDES
    //Atiende las peticiones get de la misma ruta pero con otro metodo http

    @GetMapping("/alumnos/{idAlumno}/solicitudes")
    public List<SolicitudDetalleDTO> misSolicitudes(@PathVariable Integer idAlumno){
        return solicitudAltaService.misSolicitudes(idAlumno);
    }


}
