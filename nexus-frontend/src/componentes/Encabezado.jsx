import {NavLink, useNavigate} from "react-router-dom";

import { LogOut} from "lucide-react";
import { useSesion } from "../sesion/SesionContext.jsx"


export default function Encabezado() {

    const { sesion, cerrar } = useSesion();
    const navegar = useNavigate();

    const esSecretario = sesion.tipo === "SECRETARIO";

    //se ejecuta al presionar cerrar sesion
    function salir() {
        //borra la sesion del navegador y del estado
        cerrar();
        //va al login
        navegar("/login", { replace: true });
    }

    const claseEnlace = ({ isActive }) => "menu__enlace" + (isActive ? " activo" : "");

    return (
        <header className="encabezado">
            <div className="encabezado__franja">
                <div className="contenedor">Región Veracruz · Facultad de Ingeniería Eléctrica y Electrónica</div>
            </div>

            <div className="contenedor encabezado__marca">
                <p className="marca__nombre">NEXUS</p>
                <p className="marca__lema">Sistema de altas y bajas de experiencias educativas</p>
            </div>

            <nav className="menu">
                <div className="contenedor menu__fila">
                    {esSecretario? (
                        <NavLink className={claseEnlace} to="/secretario">Solicitudes</NavLink>
                    ) : (
                        <NavLink className={claseEnlace} to="/estudiante">Mis altas</NavLink>
                    )}


                   <div className="menu__usuario">
                       <span className="menu__nombre">
                           {sesion.nombre}
                           <small className="menu__rol">{esSecretario ? "Secretaría" : "Alumno"}</small>
                       </span>

                       <button type="button" className="menu__salir" onClick={salir}>
                           <LogOut size={18}/>
                           Cerrar sesión
                       </button>
                   </div>
                </div>
            </nav>
        </header>
    );
}