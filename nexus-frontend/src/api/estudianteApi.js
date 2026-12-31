/*
  estudianteApi son las peticiones que hace la pantalla del estudiante.
  Cada función corresponde a un endpoint del backend
  Las pantallas llaman a estas funciones sin saber las rutas ni los métodos HTTP.
*/

import { pedir } from "./cliente";

export function obtenerOferta(idPeriodo) {
    return pedir("/periodos/" + idPeriodo + "/grupos");
}

export function obtenerMisSolicitudes() {
    return pedir("/alumnos/yo/solicitudes");
}

export function obtenerSituacion() {
    return pedir("/alumnos/yo/situacion");
}

//pide un alta del grupo, el alumno va en el token y la hora la pone el servidor
export function solicitarAlta(idGrupo) {
    return pedir("/alumnos/yo/solicitudes", {
        method: "POST",
        //lo que viene en el body está en formato JSON
        headers: { "Content-Type": "application/json" },
        //los datos
        body: JSON.stringify({ idGrupo: idGrupo }),
    });
}

//pide el horario declarado del alumno
export function obtenerHorario(){
    return pedir ("/alumnos/yo/horario",{
        method: "GET",
    });
}

//agrega una materia al horario por su NRC, responde el horario actualizado
export function agregarMateria(nrc){
    return pedir("/alumnos/yo/horario", {
        method: "POST",
        headers : {"Content-Type" : "application/json" },
        body: JSON.stringify({nrc}),
    });
}

//quita la materia del horario por el id de su inscripcion
export function quitarMateria(idInscripcion){
    return pedir("/alumnos/yo/horario/" + idInscripcion, {
        method:"DELETE",
    });
}

//confirma el horario, motivo solo se usa si no tiene materias
export function confirmarHorario(motivo) {

    return pedir("/alumnos/yo/horario/confirmar", {
        method:"POST",
        headers: {"Content-Type" : "application/json"},
        body: JSON.stringify({motivo}),
    });

}