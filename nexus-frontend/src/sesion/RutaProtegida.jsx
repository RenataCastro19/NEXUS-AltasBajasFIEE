
/*
* sirve para revisar las rutas antes de dibujar las pantallas
* revisa si hay sesion inciada, de que tipo es la sesion
* */

import { Navigate, Outlet } from "react-router-dom";
import { useSesion } from "./SesionContext.jsx";

export default function RutaProtegida({ tipo }) {

    const { sesion } = useSesion();

    //sin sesion , manda al login
    //el replace no deja la ruta protegida en el historial, si se da para atras no regresa a ella
    if (!sesion) {
        return <Navigate to="/login" replace />;
    }

    //hay sesion, pero del tipo equivocado, o sea que el alumno quiera acceder a un lugar solo para secretarios
    if (tipo && sesion.tipo !== tipo) {
        return <Navigate to={sesion.tipo === "SECRETARIO" ? "/secretario" : "/estudiante"} replace/>;
    }

    //paso las revisiones
    return <Outlet />;

}












