/*
* PANTALLA PRINCIPAL DEL ESTUDIANTE
* al abrir pide al back la oferta de grupos del periodo
* mientras espera muestra cargando...
* si el back falla o esta apagado muestra el mensaje de error
* cuando llega los datos, muestra cuantos grupo hay y la lista de nrc y materias
* */

import {useState} from "react";
import {useEffect} from "react";
import {obtenerOferta, solicitarAlta, obtenerMisSolicitudes} from "../../api/estudianteApi.js";
import {ID_PERIODO, ID_SECRETARIO_INICIAL} from "../../config.js";
import {NOMBRE_PERIODO} from "../../config.js";
import {ID_ALUMNO_INICIAL} from "../../config.js";
import {MOMENTO_DEMO} from "../../config.js";
import FilaGrupo from "./FilaGrupo.jsx";
import "../../estilos/estudiante.css";
import Aviso from "../../componentes/Aviso.jsx";
import MisSolicitudes from "./MisSolicitudes.jsx";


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


    //efecto pedir la oferta al abrir la pantalla
    /*useEffect hace algo al abrir la pantalla,
    recibe 2 cosas, una funcion de lo que quiere hacer y la lista de dependencias */
    useEffect(() => {
        //useEffect no acepta directamente una funcion async, asiq eu define una adentro
        async function cargar() {
            try {
                //pide la oferta y espera a que el backend responda
                const datos = await obtenerOferta(ID_PERIODO);
                //guarda la lista en el estado, react lo vuelve a dibujar y ahora si se ven los grupos
                setGrupos(datos);
                //pide las solciitudes del alumno y las guarda
                const misSolicitudes = await obtenerMisSolicitudes(ID_ALUMNO_INICIAL);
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
            //envia la solicitud alumno de prueba, el grupo del renglon y la fecha simulada
            await solicitarAlta(ID_ALUMNO_INICIAL, grupo.idGrupo, MOMENTO_DEMO);
            //si llego aqui, el back respondio bien
            setAviso({
                tipo: "ok",
                texto:"Tu solicitud de " + grupo.nombreEE + " (NRC " + grupo.nrc + ") quedó pendiente de revisión"
            })

            //vuelve a pedir las solicitudes
            setSolicitudes(await obtenerMisSolicitudes(ID_ALUMNO_INICIAL));
        }catch (e) {
            //falló
            setAviso({tipo: "error", texto: e.message });
        }
    }


    //ESTO ES LO QUE SE VE EN LA PANTALLA
    return(
        <div className="contenedor pagina">
            <Aviso aviso={aviso} alCerrar={() => setAviso(null)} />
            <h1>Altas de experiencias educativas</h1>
            <p>Periodo {NOMBRE_PERIODO}. Elige el grupo que quieras cursar.</p>

            {/* dos columnoas la oferata y mis solciitudes del estudiante*/}
            <div className="dos-columnas">

                <section>
                    <h2 className="titulo-section">Oferta de grupos</h2>
                    {cargando && <p>Cargando la oferta...</p>}
                    {error && <p>{error}</p>}
                    <p className="conteo">{grupos.length} grupos</p>
                    <ul className="catalogo">
                        {grupos.map((g) => (
                            <FilaGrupo key={g.idGrupo} grupo={g} alSolicitar={() => solicitar(g)}/>
                        ))}
                    </ul>
                </section>
                {/*columna derecha le pasa la lista de solicitudes*/}
                <MisSolicitudes solicitudes={solicitudes}/>
            </div>
        </div>
    );
}