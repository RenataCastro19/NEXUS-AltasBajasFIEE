/*
aqui guarda quien inicio sesion con su token, tipo, id y nombre en un lugar donde todo componente pueda leer,
CONTEXT es un valor compartido de React, todos los componentes que esten dentro de su Provider pueden leerlo directamente
* */
import { createContext, useContext, useState} from "react";
import { guardarSesion, leerSesion, borrarSesion} from "../api/sesion.js";

const SesionContext = createContext(null);


/*
*el SesionProvider es el componente que envielve toda la aplicacion,
* guarda la sesion en un estado y la comparte junto con dos funciones la de iniciar y la de cerrar
* */

//children es lo que va escrito dentro de sesionProvider
export function SesionProvider({ children }) {
    //este estaod de la sesion se lee del sessionstorage , si no hay sesion guardad se empieza con null
    const [sesion, setSesion] = useState(() => leerSesion());


    //la llama la pantalla de login cuando el login sale bien
    function iniciar(datos) {
        //guarda la sesion en el navegador, para que sobreviva al recargar pagina
        guardarSesion(datos);
        //la guarda en el estado, para que React redibuje lo que depende de la sesion
        setSesion(datos);
    }

    //la llama el boton de cerrar sesion
    function cerrar() {
        //la borra del navegador
        borrarSesion();
        //vacia el estaod mandará a /login
        setSesion(null);
    }

    //dibuja el Provider con el valor compartido y, dentro, todo lo que venía en children
    return (
        <SesionContext value={{sesion, iniciar, cerrar}}>
            {children}
        </SesionContext>
    );
}

//funcion para leer la sesion desde cualquier componente
export function useSesion() {
    return useContext(SesionContext);
}











