

import { useEffect, useState } from "react";
import { Navigate, useNavigate } from "react-router-dom";
import { obtenerHorario, agregarMateria, quitarMateria, confirmarHorario } from "../../api/estudianteApi.js";
import Aviso from "../../componentes/Aviso.jsx";
import "../../estilos/estudiante.css";
import TarjetaMateria from "./TarjetaMateria.jsx";

//motivos por los que un alumno puede no tener materia este periodo
const MOTIVOS = [
    { valor: "UO", texto: "Voy a acreditar mi UO" },
    { valor: "BAJA_TEMPORAL", texto: "Regreso de una baja temporal" },
    { valor: "NO_INSCRITO", texto: "No estuve inscrito el periodo anterior" },
    { valor: "OTRO", texto: "No inscribí materias en la inscripción en línea de este periodo, u otro motivo" },
];



export default function PantallaHorario() {

    //guarda el horario que madna el back
    const navegar = useNavigate();
    const [horario, setHorario] = useState(null);
    //true muentras se pide el horario por primera vez
    const [cargando, setCargando] = useState(true);
    //lo que el alumno escribe en el campo nrc
    const [nrc, setNrc] = useState("");
    //true si marco que no tiene materias inscritas
    const [sinMaterias, setSinMaterias] = useState(false);
    const [motivo, setMotivo] = useState("");
    const [aviso, setAviso] = useState(null);
    //true mientrar se espera al back, para descativar los botones
    const [enviando, setEnviando] = useState(false);

    //pide el horario al abrir la pantalla
    useEffect(() => {
        obtenerHorario()
            //cuando llega, lo guarda y React dibuja la pantalla con las materias
            .then((datos) => setHorario(datos))
            //si falla, muestra el error en la franja de abajito
            .catch((e) => setAviso({tipo: "error", texto: e.message}))
            //salga bien o mal, ya termino de cargar
            .finally(() => setCargando(false));
        //recordar que el [] es solo una vez, al abrir la pantalla
    }, []);


    //saca lista de materias del horario o una lista vacia si aun no llega
    const materias = horario?.materias ?? [];

    //decide si el boton de confirmar se pudede usar
    //confirma si tiene almenos una materia o si si no tiene manteria eligio un motivo
    const puedeConfirmar = materias.length > 0 || (sinMaterias && motivo !== "");

    //si ya esta confrimado el horario lo manda al panel de estudiante
    if (horario?.confirmado) {
        return <Navigate to="/estudiante" replace/>;
    }

    //mientras llega el horario solo muestra un mensaje, asi no se ve el formulario si al final lo va a redirigir
    if (cargando) {
        return <div className="contenedor pagina"><p>Cargando tu horario...</p></div>;
    }


//se ejecuta al enviar el formulario del nrc
    async function agregar(evento) {
        //evita que el navegador recargue la pagina
        evento.preventDefault();
        //borra el aviso anterior
        setAviso(null);
        //desactiva los botones mientras se habal con el back
        setEnviando(true);

        //intenta guardar la nueva materia en el horario, borra el campo de nrc pq ya no se va usar y desactiva la casilla de sin materias
        try {
            const materiaAgregar = await agregarMateria(nrc);
            setHorario(materiaAgregar);
            setNrc("");
            setSinMaterias(false);

        } catch (e) {
            //si el back lo rechza muestres su mensaje
            setAviso({tipo: "error", texto: e.message});
        } finally {
            //reactiva los botones
            setEnviando(false);
        }
    }


//quitar una materia

    async function quitar(materia) {

        setAviso(null);
        setEnviando(true);
        try {
            const materiaQuitar = await quitarMateria(materia.idInscripcion)
            setHorario(materiaQuitar);
        } catch (e) {
            //si falla, muestra el mensaje del back
            setAviso({tipo: "error", texto: e.message});
        } finally {
            //reactivo los botones
            setEnviando(false);
        }

    }

    async function confirmar() {
        setAviso(null);
        setEnviando(true);

        try {
            //manda el motivo solo si marcó que no tiene materias, si no manda null
            //el await espera la respuesta; si el back responde con error se salta al catch
            await confirmarHorario(sinMaterias ? motivo : null)
            navegar("/estudiante", {replace: true});
        } catch (e) {
            //si falla muestra el mensaje del back
            setAviso({tipo: "error", texto: e.message});
        } finally {
            //reactiva los botones
            setEnviando(false);
        }

    }


    return (
        <div className="contenedor pagina">
            {/* franja de mensajes de abajo; al cerrarla se borra el aviso */}
            <Aviso aviso={aviso} alCerrar={() => setAviso(null)} />

            <h1>Tu horario actual</h1>
            <p>
                Antes de pedir altas, registra los NRC de las materias que ya tienes inscritas este periodo.
                Con ellas se calculan tus créditos y tu bloque de inscripción.
            </p>


            {/* formulario del nrc: al dar agregar o enter llama a agregar */}
            <form className="horario__agregar" onSubmit={agregar}>
                <label htmlFor="nrc">NRC</label>
                <input
                    id="nrc"
                    type="text"
                    value={nrc}
                    //guarda lo que escribe en mayusculas (hay nrc de prueba con letras)
                    onChange={(e) => setNrc(e.target.value.toUpperCase())}
                    maxLength={5}
                    placeholder="Ej. 14207"
                    required
                />
                {/* se desactiva mientras se espera al back */}
                <button className="boton boton--verde" type="submit" disabled={enviando}>
                    Agregar
                </button>
            </form>

            <h2 className="titulo-seccion">Materias que cursas</h2>

            {/* cuantas materias y cuantos creditos lleva */}
            <p className="conteo">
                {materias.length} {materias.length=== 1 ? "materia" : "materias"} - {horario?.creditos ?? 0} créditos
            </p>

            {/* si todavia no agrega nada y ya cargo, se le dice */}
            {!cargando && materias.length === 0 && (
                <p className="nota">Aún no agregas materias.</p>
            )}

            {/* cuadricula de tarjetas, una por materia */}
            <div className="tarjetas">
                {materias.map((m, i) => (
                    <TarjetaMateria
                        key={m.idInscripcion}
                        materia={m}
                        color={i % 2 === 0 ? "azul" : "verde"}
                        alQuitar={() => quitar(m)}
                        enviando={enviando}
                    />
                ))}
            </div>

            {!cargando && materias.length === 0 && (
                <div className="horario__sin-materias">
                    <label>
                        <input
                            type="checkbox"
                            checked={sinMaterias}
                            onChange={(e) => setSinMaterias(e.target.checked)}
                        />
                        {" "}No tengo materias inscritas este periodo
                    </label>

                    {sinMaterias && (
                        <div className="campo-horario">
                            <label htmlFor="motivo">¿Por qué?</label>
                            <select
                                id="motivo"
                                value={motivo}
                                onChange={(e) => setMotivo(e.target.value)}
                            >
                                <option value="" disabled>Elige un motivo</option>
                                {/* una opcion por cada motivo de la constante MOTIVOS */}
                                {MOTIVOS.map((mo) => (
                                    <option key={mo.valor} value={mo.valor}>{mo.texto}</option>
                                ))}
                            </select>
                        </div>
                    )}
                </div>
            )}

            <div className="horario__confirmar">
                <p className="nota">
                    Revisa bien tu horario. Al confirmarlo ya no podrás cambiarlo; si hay un error, tendrás que acudir a la secretaría.
                </p>
                <button
                    className="boton boton--verde"
                    onClick={confirmar}
                    disabled={!puedeConfirmar || enviando}
                >
                    Confirmar horario
                </button>
            </div>
        </div>
    );
}
