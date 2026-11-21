/*
*
* pantalla del secretario
*
* */


import {useEffect, useState} from "react";
import {listarPendientes, resolverSolicitud} from "../../api/secretarioApi.js";
import {ID_SECRETARIO_INICIAL} from "../../config.js";
import Aviso from "../../componentes/Aviso.jsx";
import TablaPendientes from "./TablaPendientes.jsx";
import "../../estilos/secretario.css"

export default function PanelSecretario(){
    //las solicitudes pendientes, empieza vacia
    const [pendientes, setPendientes] = useState([]);
    //true mienstras se pide la lista por rpimera vez
    const [cargando, setCargando] = useState(true);
    //mensaje de la franja de abajo
    const [aviso, setAviso] = useState(null);
    //folio de la solicitud que se esta resolviendo ahora mismo
    const [enProceso, setEnProceso] = useState(null);

    //PEDIR LA LISTA se definie fuera de useEffect porque se usa en dos lugares al abrir la pantallla
    async function cargar() {
        try {
            setPendientes(await listarPendientes());
        } catch (e) {
            setAviso({tipo: "error", texto:e.message});
        }finally {
            setCargando(false);
        }
    }

    //al abrir la pantalla pide la lista una vez
    useEffect(() => {
        cargar();
    },[]);

    async function resolver(solicitud, accion) {
        //marca la solicitud como en proceso
        setEnProceso(solicitud.idSolicitudDetalle);
        try{
            await resolverSolicitud(solicitud.idSolicitudDetalle, accion, ID_SECRETARIO_INICIAL);

            const resultado = accion === "aceptar" ? "fue aceptada y el alumno quedó inscrito en el grupo" : " fue rechazada";
            setAviso({tipo: "ok", texto: "La solicitud " + solicitud.idSolicitudDetalle + resultado});

            await cargar();
        }catch (e) {
            setAviso({ tipo: "error", texto: e.message});
        } finally {
            setEnProceso(null);
        }
    }



    return(
        <div className="contenedor pagina">
            <Aviso aviso ={aviso} alCerrar={() => setAviso(null)}/>

            <h1>Solicitudes por resolver</h1>
            <p> Solicitudes pendientes</p>
            <h2 className= "titulo-seccion">Bandeja de entrada</h2>
            <p className= "conteo">{pendientes.length} solicitudes pendientes</p>
            {cargando && <p>Cargando solicitudes...</p>}
            {!cargando && pendientes.length === 0 && (
                <p className="nota">No hay solicitudes pendientes.</p>
            )}

            {pendientes.length > 0 && (
                <TablaPendientes solicitudes={pendientes} enProceso={enProceso} alResolver={resolver} />
            )}
        </div>
    );
}