package org.example.altasbajasfiee.controller;

import org.example.altasbajasfiee.dto.ConfirmarHorarioDTO;
import org.example.altasbajasfiee.dto.DeclararMateriaDTO;
import org.example.altasbajasfiee.dto.HorarioDTO;
import org.example.altasbajasfiee.seguridad.UsuarioSesion;
import org.example.altasbajasfiee.service.HorarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

//atiende peticiones web y devuelve json
@RestController
//todas las rutas de esta clase empiezan con /api
@RequestMapping("/api")
public class HorarioController {

    @Autowired
    private HorarioService horarioService;

    //atiende el get para el horario
    @GetMapping("/alumnos/yo/horario")
    //recibe al alumno que viene en el token
    public HorarioDTO ver(@AuthenticationPrincipal UsuarioSesion sesion) {
        //devuelve el horario del alumno que inicio sesion
        return horarioService.listar(sesion.id());
    }

    //atiende el POST para agregar una materia al horario
    @PostMapping("/alumnos/yo/horario")
    //recibe al alumno del token y el json con el nrc convertido en DeclararMateriaDTO
    public HorarioDTO agregar(@AuthenticationPrincipal UsuarioSesion sesion, @RequestBody DeclararMateriaDTO cuerpo){
        //agrega la materia con todas sus validaciones
        horarioService.declarar(sesion.id(), cuerpo.getNrc());
        //devuelve el horario ya con la materia nueva
        return horarioService.listar(sesion.id());
    }

    //atiende delete para quitar una materia del horario
    @DeleteMapping("/alumnos/yo/horario/{idInscripcion}")
    //recibe al alumno del token y el id de la inscripcion que vien en la ruta
    public HorarioDTO quitar(@AuthenticationPrincipal UsuarioSesion sesion, @PathVariable Integer idInscripcion){
        //quita la materia, revisando que sea suya y que no hay confirmado
        horarioService.quitar(sesion.id(), idInscripcion);
        //devuelve el horario ya sin esa materia
        return horarioService.listar(sesion.id());
    }

    //atiende el post para confirmar el horario y dejarlo fijo
    @PostMapping("/alumnos/yo/horario/confirmar")
    //recibe al alumno del token y el json con el motivo
    public HorarioDTO confirmar(@AuthenticationPrincipal UsuarioSesion sesion, @RequestBody ConfirmarHorarioDTO cuerpo){
        //confirma el horario, si no hay materia pide motivo
        horarioService.confirmar(sesion.id(), cuerpo.getMotivo());
        //devuelve el horario ya con confrimado true
        return horarioService.listar(sesion.id());
    }
}
