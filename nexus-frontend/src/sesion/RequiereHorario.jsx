//esta obliga al alumno a conifrmar su horario antes de usar el resto delsistema


import { useEffect, useState } from "react";
import { Navigate, Outlet } from "react-router-dom";
import { obtenerHorario } from "../api/estudianteApi.js";

export default function RequiereHorario() {

    const [confirmado, setConfirmado] = useState(null);

    const [error, setError]= useState(null);

    //pregunta al back una sola vez al entrar
    useEffect(() => {
        //cunado repsonde, guarda solo si confirmo, si falla, guarda el mensaje
        obtenerHorario()
            .then((datos) => setConfirmado(datos.confirmado))
            .catch((e) => setError(e.message));
    }, []);


    //si el back falló, muestra en lugar de la pantalla
    if(error){
        return <div className="contenedor pagina"><p className="nota">{error}</p> </div>;
    }

    //mientras no llega la respuesta, todavia no se decide nada
    if(confirmado=== null){
        return <div className="contenedor pagina"><p>Cargando...</p></div>;
    }

    if(!confirmado){
        return <Navigate to="/estudiante/horario" replace/>;

    }
    //Si ya se confirmo, deja ver la pantalla que pidio
    return <Outlet />;

}