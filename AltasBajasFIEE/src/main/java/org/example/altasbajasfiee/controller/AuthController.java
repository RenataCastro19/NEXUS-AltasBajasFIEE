package org.example.altasbajasfiee.controller;

/*
* tiene el endpoint al cual el frontend le manda la matricula,
* este es el que le pasa los datos a AuthService para que revise los datos, si
* esta correcto, responde con SesionDTO, el cual el forntend guarda para identificar al usuario
* en las sigueintes peticiones
* */

import org.example.altasbajasfiee.dto.LoginDTO;
import org.example.altasbajasfiee.dto.SesionDTO;
import org.example.altasbajasfiee.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    //se usa post y no get pq el login envia datos sencibles en el cuerpo de la peticion
    @PostMapping("/login")
    public SesionDTO login(@RequestBody LoginDTO datos) {
        return authService.iniciarSesion(datos);
    }


}
