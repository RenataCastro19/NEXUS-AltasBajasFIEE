/*
* la ficha de una sola solicutud del alumno
* muestra la materia, nrc, folio, estado y el recorrido del tramite
*
* */

import EtiquetaEstado from "../../componentes/EtiquetaEstado.jsx";

export default function SeguimientoSolicitud({ solicitud }) {
    //verifica si ya lo resolvio el secretario, si el estado no es pendiente, si se resolvio
    const resuelta = solicitud.estado !== "PENDIENTE";
    //si fue aceptada la soli
    const aceptada = solicitud.estado === "ACEPTADA";
    //si ya se resolvio la soli o si esta en revision

    //verde si se acepta, rojo si se rechaza, sin color si no hay movieminto
    let claseResultado = "";
    if (resuelta && aceptada) claseResultado = "recorrido__paso--ok";
    if(resuelta && !aceptada) claseResultado = "recorrido__paso--no";

    let textoResultado = "Resultado: aún sin respuesta";
    if (resuelta) {
        textoResultado = (aceptada ? "Aceptada" : "Rechazada") + " el " + solicitud.fechaSolucion;
    }



    return (
        <article className="ficha">
            <header className="ficha__cabecera">
                <div>
                    <h3>{solicitud.nombreEE}</h3>
                    <p>NRC {solicitud.nrc} - Folio {solicitud.idSolicitudDetalle}</p>
                </div>
                <EtiquetaEstado estado={solicitud.estado}/>
            </header>

            <ol className="recorrido">
                <li className="recorrido__paso recorrido__paso--hecho">Enviada el {solicitud.fechaSolicitud} </li>
                <li className={"recorrido__paso " + claseResultado}>{textoResultado}</li>
            </ol>
        </article>
    )



}








