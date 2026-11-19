package org.example.altasbajasfiee.controller;


import org.example.altasbajasfiee.dto.SolicitudDetalleDTO;
import org.example.altasbajasfiee.service.SecretarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/secretaria")
public class SecretarioController {

    @Autowired
    private SecretarioService secretarioService;

    //LISTAR PENDIENTES
    @GetMapping("/solicitudes/pendientes")
    public List<SolicitudDetalleDTO> pendietnes(){
        return secretarioService.listarPendientes();
    }

    //ACEPTAR UNA SOLICITUD
    @PutMapping("/solicitudes/{idSolicitud}/aceptar")
    public SolicitudDetalleDTO aceptar(@PathVariable Integer idSolicitud, @RequestParam Integer idSecretario){
        return secretarioService.aceptar(idSolicitud, idSecretario);
    }

    //RECHAZAR UNA SOLICITUD
    @PutMapping("/solicitudes/{idSolicitud}/rechazar")
    public SolicitudDetalleDTO rechazar(@PathVariable Integer idSolicitud, @RequestParam Integer idSecretario){
        return secretarioService.rechazar(idSolicitud, idSecretario);
    }







}
