/*
  ESTUDIANTE API: las peticiones que hace la pantalla del estudiante.
  Cada función corresponde a un endpoint del backend:
  - obtenerOferta          -> GET  /api/periodos/{idPeriodo}/grupos      (OfertaController)
  - obtenerMisSolicitudes  -> GET  /api/alumnos/{idAlumno}/solicitudes   (SolicitudController)
  - solicitarAlta          -> POST /api/alumnos/{idAlumno}/solicitudes   (SolicitudController)
  Las pantallas llaman a estas funciones sin saber las rutas ni los métodos HTTP.
*/


import { pedir } from "./cliente";

//devuelve la lista de grupos del periodo
export function obtenerOferta(idPeriodo) {
    return pedir("/periodos/" + idPeriodo + "/grupos");
}

//devuelve las solicitudes del alumno, las mas recientes primero
export function obtenerMisSolicitudes(idAlumno) {
    return pedir("/alumnos/" + idAlumno + "/solicitudes");
}


//evnia la solicitud de alta de un grupo.
export function solicitarAlta(idAlumno, idGrupo, momento) {

    //Si hay fecha simulada, se agrega a la direccion como momnento
    //el encoderURIComponent protege los caracteres especiales de la fecha
    const parametro = momento ? "?momento=" + encodeURIComponent(momento) : "";

    //segundo argumento de pedir : las opciones de la peticion
    return pedir("/alumnos/" + idAlumno + "/solicitudes" + parametro, {
        //metodo http post porque crea una solicitud nueva
        method: "POST",
        //avisa al back que el cuerpo va en formato json
        headers: { "Content-Type": "application/json" },
        //el cuerpo convierte el obj en el texto, que es lo que recibe SolicitudDTO
        body: JSON.stringify({ idGrupo: idGrupo}),
    });
}