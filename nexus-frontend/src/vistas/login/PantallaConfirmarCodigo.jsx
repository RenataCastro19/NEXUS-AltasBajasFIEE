


import { useState, useEffect } from "react";
import { Link, Navigate, useLocation, useNavigate } from "react-router-dom";
import { confirmarCodigo, reenviarCodigo } from "../../api/authApi.js";
import { useSesion } from "../../sesion/SesionContext.jsx";
import "../../estilos/login.css";



const SEGUNDOS_REENVIO= 60;

//limpia la matricula, sin espacio, ni mayusculas, ni Z
function limpiar(texto){
    let limpia=texto.trim().toUpperCase();
    if(limpia.startsWith("ZS")){
        limpia=limpia.substring(1);
    }
    return limpia;
}


export default function PantallaConfirmarCodigo(){

    //saber si hay sesion iniciada
    const { sesion } = useSesion();
    //funcion para cambiar la pantalla cuanod el codigo sea correcto,
    //el useNavigate cambia con una acciond el codigo no de un click como tal
    const navegar = useNavigate();


    /*leer lo que mando la pantalla de registro, es decir, la location es un obj que tiene pathname, search, hash, state y key
    * entonces este se ocupa mas adelante para poder usar el location.states que es apra acceder a ese dato del obj,
    * de ahi el location.state es la info que se mandó accediento por ejemplo a matricula */
    const location= useLocation();

    /*aqui se accede a la propiedad que se mando, siendo matricula o correo,
     preguntando si state existe, da la matricula, si no existe se deja como texto vacio*/
    const matriculaRecibida = location.state?.matricula || "";
    const correoRecibido = location.state?.correo || "";

    /*aqui se invierte el valor booleano, es decir, si tenemos matricula es false entonces no se pide(no se dibuja el campo)
    * si no hay matricula es true entonces si se pide,(se dibuja el campo)*/
    const pedirMatricula = !matriculaRecibida;



    /*estados de la pantalla
    * useState funciona devolviendo [valor, funcion para cambiar]
    entonces al llamar la funcion guarda el nuevo valor en el set y se modifica */

    const [matricula, setMatricula] = useState(matriculaRecibida);
    const [correo, setCorreo] = useState(correoRecibido);
    const [codigo, setCodigo] = useState("");
    const [segundos, setSegundos] = useState(SEGUNDOS_REENVIO);
    const [error, setError] = useState(null);
    const [aviso, setAviso] = useState(null);
    const [enviando, setEnviando]= useState(false);

    //cuenta regresiva, se vuelve a ejecutar cada que cambia los segundos
    useEffect(() => {

        //si ya llego a 0 segundos, el boton reenviar queda activo
        if( segundos === 0){
            return;
        }

        //programa que dentro de 1sg se le resta 1 a los segundos
        const id= setTimeout(() => setSegundos(segundos -1), 1000);

        //cancela el temporizador pendiente antes de programar el sgt o si se sale de la pantalla, o sea que ya metio el codigo
        return () => clearTimeout(id);

        //vigila segundo, cada que cambia se vuelve a ejecutar el efecto
    },[segundos]);

    //si ya hay sesion no tiene caso confirmar un registro
    //si hya sesion manda al login
    if(sesion){
        return <Navigate to="/login" replace/>;
    }


    //se ejecuta cuando se envia el formulario
    async function confirmar(evento){
        //evita que el navegador recargue la pagina, pq si no se pierde la informacion
        evento.preventDefault();
        //borra el error y el aviso anterior, si habia, aviso por ejemplo de codigo incorrecto o asi
        setError(null);
        setAviso(null);

        //si el codigo no tiene 6 caracteres, manda error, pero permanece en la pantalla pero sale de la funcion
        if(codigo.length!== 6){
            setError("El código tiene 6 dígitos");
            return;
        }

        //marca que se comunica con el back, entonces se desactiva el boton,
        setEnviando(true);

        try {
            //se comunica con el back
            const datos = await confirmarCodigo(limpiar(matricula), codigo);

            //si la cuenta ya se creom manda al login
            navegar("/login", {
                replace: true,//reemplaza esta pantalla en el historial para que al regresar atras no regrese a la pnatalla del codigo
                state: { mensaje:datos.mensaje},
            });



            //si el codigo esta mal, vencido o no hay intentos, se muestra el mensaje
        }catch (e) {
            setError(e.message);
        } finally {
            //se reactiva si sale mal o bien es para reactivar los botones
            setEnviando(false);
        }
    }


    //se ejecuta al dar click en reenviar codigo
    async function reenviar(){
        //borramos mensajes anteriores
        setError(null);
        setAviso(null);

        //al reenviar te pide la matricula, si no esta tu matricula, no se puede enviar, no llegó desde el registro
        if(limpiar(matricula) === ""){
            setError("Escribe tu matrícula.");
            return;
        }

        //se desactivan los botones, habal con el back
        setEnviando(true);

        try{
            const datos= await reenviarCodigo(limpiar(matricula));
            //guarda el correo que respondio el back
            setCorreo(datos.correo);
            setAviso("Te enviamos un código nuevo a tu correo.");
            //borra el codigo escrito anterior, pq ese ya no sive
            setCodigo("");
            //reinicia el contador
            setSegundos(SEGUNDOS_REENVIO);

        }catch (e){
            //error si no han pasado lso 60 sg del reenvio
            setError(e.message);
        }finally {
            //reactiva botones
            setEnviando(false);
        }

    }

    return (
        <main className="login">
            <div className="login__imagen" aria-hidden="true"></div>

            <section className="login__panel">
                <p className="login__institucion">Universidad Veracruzana</p>

                <div className="login__contenido">
                    <h1 className="login__marca">NEXUS</h1>
                    <p className="login__titulo">Confirma tu correo</p>

                    {correo ? (
                        <p className="login__texto">
                            Enviamos un código de 6 dígitos a <strong>{correo}</strong>. Escríbelo para crear tu cuenta. Vence en 15 minutos.
                        </p>
                    ) : (
                        <p className="login__texto">
                            Escribe tu matrícula y el código de 6 dígitos que te llegó a tu correo institucional.
                        </p>
                    )}


                    <form onSubmit={confirmar}>

                        {pedirMatricula && (
                            <div className="campo">
                                <label htmlFor="matricula">Matrícula</label>
                                <input
                                    id="matricula"
                                    type="text"
                                    value={matricula}
                                    onChange={(e) => setMatricula(e.target.value)}
                                    maxLength={10}
                                    autoComplete="username"
                                    required
                                />
                            </div>
                        )}

                        <div className="campo">
                            <label htmlFor="codigo">Código</label>
                            <input
                                id="codigo"
                                className="campo__codigo"
                                type="text"
                                inputMode="numeric"
                                autoComplete="one-time-code"
                                value={codigo}
                                onChange={(e) => setCodigo(e.target.value.replace(/\D/g, ""))}
                                maxLength={6}
                                required
                            />
                        </div>

                        {error && <p className="login__error">{error}</p>}
                        {aviso && <p className="login__aviso">{aviso}</p>}

                        <button className="boton boton--verde login__boton" type="submit" disabled={enviando}>
                            {enviando ? "Confirmando..." : "Confirmar"}
                        </button>
                    </form>

                    <button
                        type="button"
                        className="login__reenviar"
                        onClick={reenviar}
                        disabled={segundos > 0 || enviando}
                    >
                        {segundos > 0 ? "Reenviar código en " + segundos + " s" : "Reenviar código"}
                    </button>

                    <div className="login__enlaces">
                        <Link to="/registro">Volver al registro</Link>
                    </div>
                </div>

                <p className="login__pie">
                    {new Date().getFullYear()} Universidad Veracruzana. Facultad de Ingeniería Eléctrica y Electrónica.
                </p>
            </section>
        </main>
    );




}










