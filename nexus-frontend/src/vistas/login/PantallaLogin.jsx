



import { useState } from "react";
import { Link, Navigate, useLocation, useNavigate } from "react-router-dom";
import { iniciarSesion } from "../../api/authApi.js";
import { useSesion } from "../../sesion/SesionContext.jsx";
import { Eye, EyeOff } from "lucide-react";
import "../../estilos/login.css";

function rutaInicio(tipo){
    return tipo === "SECRETARIO" ? "/secretario" : "/estudiante";
}


export default function PantallaLogin() {

    //de la sesion compartida , la sesion actual y la funcion para iniciar
    const { sesion, iniciar } = useSesion();
    //funcion para cambiar de pantalla desde el codigo
    const navegar = useNavigate()
    //lee el mensaje que manda la pantalla del codigo cuando se crea la cuenta, si no hay queda vacio
    const location= useLocation();
    const mensajeRegistro= location.state?.mensaje || "";

    //estos son los estados del formulario

    const [matricula, setMatricula] = useState("");
    const [contrasena, setContrasena] = useState("");
    //la contraseña se ve como puntos con false y con true con letras
    const [verContrasena, setVerContrasena] = useState(false);

    const [error, setError] = useState(null);
    //true mientras se espera la respuesta del backend
    const [enviando, setEnviando] = useState(false);

    //si hay sesion, se redirige a su pantalla en vez de mostrar el formulario
    if (sesion) {
        return <Navigate to={rutaInicio(sesion.tipo)} replace />;
    }

    //se ejecuta al enviar el formulario con el boton o el enter
    async function entrar(evento) {
        //hace que evite que el navegador recarge la pagina
        evento.preventDefault();
        setError(null);
        setEnviando(true);

        //limpieza de matricula
        let limpia = matricula.trim().toUpperCase();
        // si llegana  escribrila con z la quita para quedarnos namas con S22000000
        if(limpia.startsWith("ZS")) {
            limpia = limpia.substring(1);
        }

        try {
            //la contraseña se manda tal cual
            const  datos = await iniciarSesion(limpia, contrasena);
            //guarda la sesion en sessionStorage y en el estaod compartido
            iniciar(datos);
            //va a la pantalla que le toca
            navegar(rutaInicio(datos.tipo), { replace: true});
        } catch (e) { //datos incorrectos o sin conexxion
            setError(e.message);
        } finally {
            setEnviando(false);
        }
    }

    return  (
        <main className="login">
            <div className="login__imagen" aria-hidden="true"></div>

            <section className="login__panel">
                <p className="login__institucion">Universidad Veracruzana</p>

                <div className="login__contenido">
                    <h1 className="login__marca">NEXUS</h1>
                    <p className="login__titulo">Inicio de sesión</p>

                    <form onSubmit={entrar}>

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
                            <p className="campo__ayuda">Ejemplo: S22019640</p>
                        </div>

                        <div className="campo">
                            <label htmlFor="contrasena">Contraseña</label>
                            <div className="campo__con-boton">
                                <input
                                    id="contrasena"
                                    type={verContrasena ? "text" : "password"}
                                    value={contrasena}
                                    onChange={(e) => setContrasena(e.target.value)}
                                    autoComplete="current-password"
                                    required
                                />
                                <button
                                    type="button"
                                    className="campo__ojo"
                                    onClick={() => setVerContrasena(!verContrasena)}
                                    aria-label={verContrasena ? "Ocultar contraseña" : "Mostrar contraseña"}
                                >
                                    {verContrasena ? <EyeOff size={22} /> : <Eye size={22} />}
                                </button>
                            </div>
                            <p className="campo__ayuda">Es tu contraseña de NEXUS, no la de tu cuenta institucional.</p>
                        </div>
                        {mensajeRegistro && <p className="login__aviso">{mensajeRegistro}</p>}
                        {error && <p className="login__error">{error}</p>}

                        <button className="boton boton--verde login__boton" type="submit" disabled={enviando}>
                            {enviando ? "Entrando..." : "Iniciar sesión"}
                        </button>
                    </form>

                    <div className="login__enlaces">
                        <Link to="/registro">¿Aún no tienes cuenta? Regístrate</Link>
                        <Link to="/recuperar-contrasena">¿Quieres cambiar o recuperar tu contraseña?</Link>
                    </div>
                </div>

                <p className="login__pie">
                    {new Date().getFullYear()} Universidad Veracruzana. Facultad de Ingeniería Eléctrica y Electrónica.
                </p>
            </section>
        </main>
    );
}














