package org.example.altasbajasfiee.controller;


import org.example.altasbajasfiee.dto.SolicitudDetalleDTO;
import org.example.altasbajasfiee.seguridad.UsuarioSesion;
import org.example.altasbajasfiee.service.SecretarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/secretaria")
public class SecretarioController {

    @Autowired
    private SecretarioService secretarioService;

    //LISTAR PENDIENTES
    @GetMapping("/solicitudes/pendientes")
    public List<SolicitudDetalleDTO> pendientes(){
        return secretarioService.listarPendientes();
    }

    //ACEPTAR UNA SOLICITUD
    @PutMapping("/solicitudes/{idSolicitud}/aceptar")
    public SolicitudDetalleDTO aceptar(@PathVariable Integer idSolicitud,
                                       //el secre que inicio sesion, su id sale del token
                                       @AuthenticationPrincipal UsuarioSesion sesion){
        //sesion.id() es el idUsuario del secre, el servicios lo guarda como quien resuleve la soli
        return secretarioService.aceptar(idSolicitud, sesion.id());
    }

    //RECHAZAR UNA SOLICITUD
    @PutMapping("/solicitudes/{idSolicitud}/rechazar")
    public SolicitudDetalleDTO rechazar(@PathVariable Integer idSolicitud, @AuthenticationPrincipal UsuarioSesion sesion){
        return secretarioService.rechazar(idSolicitud, sesion.id());
    }







}
