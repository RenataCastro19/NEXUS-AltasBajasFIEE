/*
  ESTUDIANTE API: las peticiones que hace la pantalla del estudiante.
  Cada función corresponde a un endpoint del backend:
  - obtenerOferta          -> GET  /api/periodos/{idPeriodo}/grupos      (OfertaController)
  - obtenerMisSolicitudes  -> GET  /api/alumnos/{idAlumno}/solicitudes   (SolicitudController)
  - solicitarAlta          -> POST /api/alumnos/{idAlumno}/solicitudes   (SolicitudController)
  Las pantallas llaman a estas funciones sin saber las rutas ni los métodos HTTP.
*/

import { pedir } from "./cliente";

export function obtenerOferta(idPeriodo) {
    return pedir("/periodos/" + idPeriodo + "/grupos");
}

export function obtenerMisSolicitudes() {
    return pedir("/alumnos/yo/solicitudes");
}

// momento es la fecha simulada; si viene vacío, el backend usa la fecha real.
export function solicitarAlta(idGrupo, momento) {
    const parametro = momento ? "?momento=" + encodeURIComponent(momento) : "";
    return pedir("/alumnos/yo/solicitudes" + parametro, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ idGrupo: idGrupo }),
    });
}