/*
* PANTALLA PRINCIPAL DEL ESTUDIANTE
* al abrir pide al back la oferta de grupos del periodo
* mientras espera muestra cargando...
* si el back falla o esta apagado muestra el mensaje de error
* cuando llega los datos, muestra cuantos grupo hay y la lista de nrc y materias
* */

import {useEffect, useState} from "react";
import {obtenerMisSolicitudes, obtenerOferta, obtenerSituacion, solicitarAlta} from "../../api/estudianteApi.js";
import FilaGrupo from "./FilaGrupo.jsx";
import "../../estilos/estudiante.css";
import Aviso from "../../componentes/Aviso.jsx";
import MisSolicitudes from "./MisSolicitudes.jsx";
import { Search } from "lucide-react";


export default function PanelEstudiante (){
    //ESTO ES LO QUE SE PIDE AL BACK PARA LA PANTALLA
    //ESTADOS, los useState devuelven 2 cosas [valor actual, funcion para cambairlo]
    //UseState GUARDA LOS DATOS QUE CAMBIAN
    //lista de gtupos, empieza vacia porque al abrir la apntalla no llega nada del backend
    const [grupos, setGrupos] = useState([]);
    //al abrir la pantalla, la peticion apenas va a empezar, empieza con true
    const [cargando, setCargando] = useState(true);
    //texto de error, si es que hay, empieza con null o sea sin error
    const [error, setError] = useState(null);
    //el mensjae que se muestra en la franja de abajo
    const [aviso, setAviso] = useState(null);
    //las solciitudes del alumno, para columna mis solicitudes, empieza vacia
    const [solicitudes, setSolicitudes] = useState([]);

    const [ busqueda, setBusqueda] = useState("");

    const [situacion, setSituacion] = useState(null);

    //efecto pedir la oferta al abrir la pantalla
    /*useEffect hace algo al abrir la pantalla,
    recibe 2 cosas, una funcion de lo que quiere hacer y la lista de dependencias */
    useEffect(() => {
        //useEffect no acepta directamente una funcion async, asiq eu define una adentro
        async function cargar() {
            try {
                //se pide situacion pq de ahi sale el periodo activo
                const miSituacion = await obtenerSituacion();
                //guarda la situacion para mostrar el recuadro y saber si puede solicitar
                setSituacion(miSituacion);
                //pide la oferta y espera a que el backend responda
                const datos = await obtenerOferta(miSituacion.idPeriodo);
                //guarda la lista en el estado, react lo vuelve a dibujar y ahora si se ven los grupos
                setGrupos(datos);
                //pide las solciitudes del alumno y las guarda
                const misSolicitudes = await obtenerMisSolicitudes();
                setSolicitudes(misSolicitudes);
            } catch (e) {
                //si pedir() lanzó error, se guarda un texto para mostrarlo
                setError(e.message);
            } finally {
                //finally corre siempre, hay error o no, en ambos casos ya termino de cargar
                setCargando(false);
            }
        }
        cargar();

    }, []);


    /*ESE SE EJECUTA AL HACER CLICK EN "Solicitar alta" de un renglon */
    async function solicitar(grupo){
        try {
            //solo el grupo, el alumno va en el token
            await solicitarAlta(grupo.idGrupo);
            //si llego aqui, el back respondio bien
            setAviso({
                tipo: "ok",
                texto:"Tu solicitud de " + grupo.nombreEE + " (NRC " + grupo.nrc + ") quedó pendiente de revisión"
            });

            //vuelve a pedir las solicitudes para que aparezca la nueva
            setSolicitudes(await obtenerMisSolicitudes());
        }catch (e) {
            //falló, el back rechazo la solicitud
            setAviso({tipo: "error", texto: e.message });
        }
    }


    const textoBuscado = busqueda.trim().toUpperCase();

    const gruposVisibles = textoBuscado === "" ? grupos : grupos.filter((g) => g.nrc.toUpperCase().startsWith(textoBuscado));

    //namas formato de la fecha y hora
    function fecha(texto){
        if(!texto) return "";
        const [anio, mes, dia] = texto.split("-");
        return dia + "/" + mes + "/" + anio;
    }
    function hora(texto){
        return texto ? texto.slice(0, 5) : "";
    }

    //ESTO ES LO QUE SE VE EN LA PANTALLA
    return(
        <div className="contenedor pagina">
            <Aviso aviso={aviso} alCerrar={() => setAviso(null)} />
            <h1>Altas de experiencias educativas</h1>
            <p>Periodo {situacion?.nombrePeriodo}. Elige el grupo que quieras cursar.</p>

            {situacion && (
                <div className={"situacion " + (situacion.ventanaAbierta ? "situacion--abierta" : "situacion--cerrada")}>
                    <p><strong>{situacion.nombreBloque}</strong> - {situacion.creditosSemestre} créditos este periodo</p>
                    {situacion.fechaInicio ? (
                        <p>
                            Tu ventana de altas: del {fecha(situacion.fechaInicio)} al {fecha(situacion.fechaFin)} a
                            las {hora(situacion.horaLimite)}.{" "}
                            <strong>{situacion.ventanaAbierta ? "Abierta" : "Cerrada"}</strong>
                        </p>
                    ) : (
                        <p>La secretaría aún no publica las fechas de tu bloque.</p>
                    )}
                </div>
            )}
            {/* dos columnoas la oferata y mis solciitudes del estudiante*/}
            <div className="dos-columnas">

                <section>
                    <h2 className="titulo-seccion">Oferta de grupos</h2>

                    <div className="buscador">
                        <Search size={18} className="buscador__icono" aria-hidden="true" />
                        <input
                            type="search"
                            className="buscador__campo"
                            value={busqueda}
                            onChange={(e) => setBusqueda(e.target.value)}
                            placeholder="Buscar por NRC"
                            maxLength={5}
                            aria-label="Buscar grupo por NRC"
                        />
                    </div>

                    {cargando && <p>Cargando la oferta...</p>}
                    {error && <p>{error}</p>}

                    <p className="conteo">
                        {textoBuscado === ""
                            ? grupos.length + " grupos"
                            :gruposVisibles.length + " de " + grupos.length + " grupos"}
                    </p>

                    {!cargando && textoBuscado !== "" && gruposVisibles.length === 0 && (
                        <p className="nota">No hay ningún grupo con el NRC {textoBuscado}.</p>
                    )}

                    <ul className="catalogo">
                        {gruposVisibles.map((g) => (
                            <FilaGrupo key={g.idGrupo}
                                       grupo={g}
                                       alSolicitar={() => solicitar(g)}
                                        puedeSolicitar={situacion?.ventanaAbierta}
                            />
                        ))}
                    </ul>
                </section>
                {/*columna derecha le pasa la lista de solicitudes*/}
                <MisSolicitudes solicitudes={solicitudes}/>
            </div>
        </div>
    );
}