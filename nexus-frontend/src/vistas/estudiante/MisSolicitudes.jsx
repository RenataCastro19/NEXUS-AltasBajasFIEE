/*Esta es la columna de la derecha de la pantalla de estudiante
* recibe la lista de solicitudes del alumno y dibuja una ficha, si no
* hay nada solo sale el mensjae que indica para que sirve */

import SeguimientoSolicitud from "./SeguimientoSolicitud.jsx";


export default function MisSolicitudes({ solicitudes }) {
    //lista de las solciitudes pendientes y se cuentan cuantas son
    const pendientes = solicitudes.filter((s) => s.estado === "PENDIENTE").length;


    return (
        <aside className="lateral">
            <h2 className="titulo-seccion">Mis solicitudes</h2>
            <p className="conteo">{pendientes} en revisión</p>

            {solicitudes.length === 0 && (
                <p className="nota">Todavía no has enviado solicitudes.</p>
            )}

            {solicitudes.map((s) => (
                <SeguimientoSolicitud key ={s.idSolicitudDetalle} solicitud={s} />
            ))}
        </aside>
    )


}


