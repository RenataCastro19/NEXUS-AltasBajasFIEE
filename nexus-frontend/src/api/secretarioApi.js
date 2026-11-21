///*
//   SECRETARIO API: las peticiones que hace la pantalla del secretario.
//   Cada función corresponde a un endpoint del backend (SecretarioController):
//   - listarPendientes   -> GET /api/secretaria/solicitudes/pendientes
//   - resolverSolicitud  -> PUT /api/secretaria/solicitudes/{id}/aceptar  o  .../rechazar
//   La ruta del backend es /secretaria (la del @RequestMapping), aunque en el frontend la pantalla sea /secretario.
// */


import { pedir } from "./cliente.js";

export function listarPendientes() {
    return pedir("/secretaria/solicitudes/pendientes");
}

export function resolverSolicitud(idSolicitud, accion, idSecretario) {
    return pedir("/secretaria/solicitudes/" + idSolicitud + "/" + accion + "?idSecretario=" + idSecretario, {
        method: "PUT",
    });
}