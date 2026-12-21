package org.example.altasbajasfiee.service;

/*
* revisa la matricula y contraseñ y si son correctas, crea la sesio con su token
* el flujo es :
* es un alumno? se inciia la sesion como tipo alumno
* es personal? solo se inicia sesion si su rol es secretario
*
* */

import org.example.altasbajasfiee.dto.LoginDTO;
import org.example.altasbajasfiee.dto.SesionDTO;
import org.example.altasbajasfiee.exception.ReglaNegocioException;
import org.example.altasbajasfiee.model.Alumno;
import org.example.altasbajasfiee.model.Usuario;
import org.example.altasbajasfiee.repository.AlumnoRepository;
import org.example.altasbajasfiee.repository.UsuarioRepository;
import org.example.altasbajasfiee.repository.UsuarioRolRepository;
import org.example.altasbajasfiee.seguridad.JwtServicio;
import org.example.altasbajasfiee.seguridad.UsuarioSesion;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class AuthService {

    private static final String INCORRECTO = "Matricula o contraseña incorrecta";

    @Autowired
    private AlumnoRepository alumnoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private UsuarioRolRepository usuarioRolRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtServicio jwtServicio;

    @Transactional(readOnly = true)
    //metodo que recibe los datos del login y devuelve la sesion si  esta bien
    public SesionDTO iniciarSesion(LoginDTO datos) {
        //se revisan campos vacios
        if (datos.getMatricula() == null || datos.getContrasena() == null || datos.getMatricula().isBlank() || datos.getContrasena().isBlank()) {
            throw new ReglaNegocioException("Escribe tu matricula y tu contraseña");
        }

        //variable local -----trim quita espacios al inicio y al final
        String matricula = datos.getMatricula().trim();

        //AQUI PARTE 1, es alumno?
        //busca en la tabla de alumnos por matricula, devuelve el optional con el alumno, si es que existe, si no vacio
        Optional<Alumno> alumno = alumnoRepository.findByMatriculaAlumno(matricula);
        //true si encontro un alumno
        if (alumno.isPresent()) {
            //saca el alumno del optional
            Alumno a = alumno.get();
            //la parte de matches(textoEscrito, hashGuardado) cifra lo escrito y lo compara con el hash pero nunca se descifra
            //BCrypt es de un solo sentido, no podemos recuperar la contraseña original desde el hash
            //y el ! hace que solo entre el if si es que no es correcta la contraseña, no coincide
            if (!passwordEncoder.matches(datos.getContrasena(), a.getContrasena())) {
                throw new ReglaNegocioException(INCORRECTO);
            }

            //si es la contreaseña correcta, se arma el UsuarioSesion(con el id, tipo de usuario y nombre)
            return crearSesion(new UsuarioSesion(a.getIdAlumno(), "ALUMNO", a.getNombreAlumno()));
        }


        //AQUI PARTE 2, es personal?
        //aqui el usuario no es alumno
        //se busca el usuario en el optional de usuarioRepository, si exite lanza el usuario
        Usuario u = usuarioRepository.findByMatriculaUsuario(matricula).orElseThrow(() -> new ReglaNegocioException(INCORRECTO));

        //se revisa al contraseña del personal, se cifra lo que se escribio y lo compara con matches , el if entra cuando NO coindicen
        if(!passwordEncoder.matches(datos.getContrasena(), u.getContrasena())) {
            throw new ReglaNegocioException(INCORRECTO);
        }
        //la contraseña es correcta, pero solo entran los secretario
        //consulta que devuelve true/false si existe un registro que relacione este usuario (por su id) con el rol de nombre "SECRETARIO"
        boolean esSecretario = usuarioRolRepository.existsByUsuarioIdUsuarioAndRolNombreRol(u.getIdUsuario(), "SECRETARIO");

        //si no tiene el rol, se rechaza aunque la contraseña sea correcta
        if(!esSecretario){
            throw new ReglaNegocioException("tu cuenta no tiene acceso a este sistema");
        }

        //correcto, sesion de tipo secretario con el id y el nombre de usuario
        return crearSesion(new UsuarioSesion(u.getIdUsuario(), "SECRETARIO", u.getNombreUsuario()));


    }

    //crea el token y arma la respuesta
    //metodo solo de esta clase
    private SesionDTO crearSesion(UsuarioSesion usuario){
        //pide el servicio JWT que gener el token firmado con los datos del usuario
        String token = jwtServicio.generarToken(usuario);
        //construye la respuesta con token, tipo de usuario, id y nombre
        return new SesionDTO(token, usuario.tipo(), usuario.id(), usuario.nombre());
    }

}
