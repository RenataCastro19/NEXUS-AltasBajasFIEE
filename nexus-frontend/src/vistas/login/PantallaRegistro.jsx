import { useState, useEffect } from "react";
import { Link, Navigate, useNavigate } from "react-router-dom";
import { obtenerCarreras, registrar } from "../../api/authApi.js";
import { useSesion } from "../../sesion/SesionContext.jsx";
import { Eye, EyeOff } from "lucide-react";
import "../../estilos/login.css";

/*
* pantalla para que el alumno cree su cuenta de nexus
* */

export default function PantallaRegistro() {

    const {sesion} = useSesion();
    //funcion para cambiar la pantalla cunaod el registro salga bien
    const navegar = useNavigate();

    //lista de carreras que llega del backend, empieza vacia
    const [carreras, setCarreras] = useState([]);
    //estado por cada campo del form, empiezan vacios
    const [matricula, setMatricula] = useState("");
    const [nombre, setNombre] = useState("");
    const [idCarrera, setIdCarrera] = useState("");
    const [contrasena, setContrasena] = useState("");
    const [confirmar, setConfirmar] = useState("");
    //false se ven los puntos, true se ven las letras
    const [verContrasena, setVerContrasena] = useState(false);
    //texto del errror, si es null no hay error
    const [error, setError] = useState(null);
    //true mienstras se espera al back
    const [enviando, setEnviando] = useState(false);


    //ejecuta las funcion que le pasas depues de que la pantalla se dibuja
    useEffect(() => {
        //hace la peticion al back
        obtenerCarreras()
            //el then se usa para hacer algo cunaod llege lo que se pidio
            //el arreglo de las carreras se le llama lista
            //entonces cunado llega la info de lista, cambia de estado y vuelve a dibujar
            .then((lista) => setCarreras(lista))
            //si falla, guarda el error
            .catch((e) => setError(e.message));

    }, []);

    //si hay sesion no tiene caso registrarse , manda al login y de ahi lo manda al panel
    if (sesion){
        return <Navigate to="/login" replace />;
    }

    //se ejecuta al enviar el formulario
    async function registrarse(evento){
        //evita que el navegador recargue la pagina, que es lo que hace un form por defecto
        evento.preventDefault();
        //borra el error anterior, si habia
        setError(null);

        //comparamos contraseñas
        if(contrasena !== confirmar){
            setError("Las contraseñas no coinciden.");
            return;
        }

        //limpiar la matricula
        let limpia = matricula.trim().toUpperCase();

        if(limpia.startsWith("ZS")) {
            limpia = limpia.substring(1);
        }

        //se envia el form, habla con el back, entonces se desactiva el boton de enviar
        setEnviando(true);

        try {
            //se manda el registro, el await es para esperar la respuesta del back antes de seguir, si es error va al catch
            const datos = await registrar(
                limpia,
                nombre.trim(),
                Number(idCarrera),
                contrasena
            );
            //se va a la pantalla del codigo
            navegar("/registro/confirmar", {
                state: { matricula: limpia, correo: datos.correo },
            });
        } catch (e) {
            setError(e.message);
        }finally {
            //este se ejecuta si sale bien o mal, es para reactivar el boton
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
                    <p className="login__titulo">Crear cuenta</p>

                    <form onSubmit={registrarse}>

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
                            <label htmlFor="nombre">Nombre completo</label>
                            <input
                                id="nombre"
                                type="text"
                                value={nombre}
                                onChange={(e) => setNombre(e.target.value)}
                                maxLength={200}
                                autoComplete="name"
                                required
                            />
                        </div>

                        <div className="campo">
                            <label htmlFor="carrera">Carrera</label>
                            <select
                                id="carrera"
                                value={idCarrera}
                                onChange={(e) => setIdCarrera(e.target.value)}
                                required
                            >
                                <option value="" disabled>Elige tu carrera</option>

                                {carreras.map((c) => (
                                    <option key={c.idProgramaEducativo} value={c.idProgramaEducativo}>
                                        {c.nombreProgramaEducativo}
                                    </option>
                                ))}
                            </select>
                        </div>

                        <div className="campo">
                            <label htmlFor="contrasena">Contraseña</label>
                            <div className="campo__con-boton">
                                <input
                                    id="contrasena"
                                    type={verContrasena ? "text" : "password"}
                                    value={contrasena}
                                    onChange={(e) => setContrasena(e.target.value)}
                                    minLength={8}
                                    maxLength={72}
                                    autoComplete="new-password"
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
                            <p className="campo__ayuda">Entre 8 y 72 caracteres. Es tu contraseña de NEXUS, no la de tu cuenta institucional.</p>
                        </div>

                        <div className="campo">
                            <label htmlFor="confirmar">Confirmar contraseña</label>
                            <input
                                id="confirmar"
                                type={verContrasena ? "text" : "password"}
                                value={confirmar}
                                onChange={(e) => setConfirmar(e.target.value)}
                                autoComplete="new-password"
                                required
                            />
                        </div>

                        {error && <p className="login__error">{error}</p>}

                        <button className="boton boton--verde login__boton" type="submit" disabled={enviando}>
                            {enviando ? "Enviando..." : "Registrarme"}
                        </button>
                    </form>

                    <div className="login__enlaces">
                        <Link to="/login">¿Ya tienes cuenta? Inicia sesión</Link>
                    </div>
                </div>

                <p className="login__pie">
                    © {new Date().getFullYear()} Universidad Veracruzana. Facultad de Ingeniería Eléctrica y Electrónica.
                </p>
            </section>
        </main>
    );
}