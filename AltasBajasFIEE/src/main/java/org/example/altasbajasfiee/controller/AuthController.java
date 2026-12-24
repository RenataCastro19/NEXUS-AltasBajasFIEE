package org.example.altasbajasfiee.controller;

/*
* tiene el endpoint al cual el frontend le manda la matricula,
* este es el que le pasa los datos a AuthService para que revise los datos, si
* esta correcto, responde con SesionDTO, el cual el forntend guarda para identificar al usuario
* en las sigueintes peticiones
* también tiene los endpoints del registro: lista de carreras, registrar, confirmar el código y reenviarlo
* */

import org.example.altasbajasfiee.dto.CodigoDTO;
import org.example.altasbajasfiee.dto.LoginDTO;
import org.example.altasbajasfiee.dto.RegistroDTO;
import org.example.altasbajasfiee.dto.SesionDTO;
import org.example.altasbajasfiee.model.ProgramaEducativo;
import org.example.altasbajasfiee.repository.ProgramaEducativoRepository;
import org.example.altasbajasfiee.service.AuthService;
import org.example.altasbajasfiee.service.RegistroService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private RegistroService registroService;

    @Autowired
    private ProgramaEducativoRepository programaEducativoRepository;

    //se usa post y no get pq el login envia datos sencibles en el cuerpo de la peticion
    @PostMapping("/login")
    public SesionDTO login(@RequestBody LoginDTO datos) {
        return authService.iniciarSesion(datos);
    }

    //lista de carrera para el selecdtor del forumlario de registro
    @GetMapping("/registro/carreras")
    public List<ProgramaEducativo> carreras(){
        return programaEducativoRepository.findAll();

    }

    //vlida los datos, guarda el codigo y lo envia
    @PostMapping("/registro")
    public Map<String, String> registrar(@RequestBody RegistroDTO datos){
        String correo= registroService.registrar(datos);

        return Map.of("correo", correo);
    }


    @PostMapping("/registro/confirmar")
    public Map<String, String> confirmar(@RequestBody CodigoDTO datos){
        registroService.confirmar(datos);
        return Map.of("mensaje", "Tu cuenta quedó creada. Ya puedes iniciar sesión.");
    }

    @PostMapping("/registro/reenviar")
    public Map<String, String> reenviar(@RequestBody CodigoDTO datos){
        String correo = registroService.reenviar(datos);
        return Map.of("correo", correo);
    }
}
