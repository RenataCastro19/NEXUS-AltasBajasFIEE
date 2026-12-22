/*
  CLIENTE: función base que hace TODAS las peticiones al backend.
  - Une la dirección del backend (API) con la ruta pedida y hace la petición con fetch.
  -si hay sesion, agrega el token en el encabezado Authorization, asi el bacekn sabe quien hace la peticion
  - Si el backend está apagado, lanza un error con un mensaje claro.
  - Si el backend responde con error (400, 404, 500...), borra la sesion y manda al usuario a la pantalla de inicio de sesion
  - si hay otro error toma el "mensaje" que manda ManejadorExcepciones
    y lo lanza como Error, para que la pantalla lo muestre tal cual.
  - Si todo sale bien, devuelve los datos ya convertidos de JSON a JavaScript.
  Los demás archivos de la carpeta api la usan para no repetir esta lógica.
*/

import { API } from "../config";
import { leerSesion, borrarSesion} from "./sesion.js";

//FUNCION QUE HACE CUALQUIER PETICION AL BACKEND Y DEVULVE LOS DATOS YA CONVERTIDOS
// es async porque dentro usa awit y hace qe espere a que el back responda
export async function pedir(ruta, opciones = {}) {

    //lee la sesion guardada para saber si hay token
    const sesion = leerSesion();

    //copia los encabezado que hay mandado quien llamo, y crea un obj nuevo con las mismas propiedades
    const encabezados = { ...(opciones.headers || {})};

    //si hay sesion, agrega el tokn
    if(sesion && sesion.token) {
        encabezados.Authorization = "Bearer " + sesion.token;
    }
    //variable donde se guardara la respuesta del backend y
    // se declara con let antes del try para poder usarla despues del bloque
    let respuesta;

    //INTENTA HACER LA CONEXION si el back esta apagado o no hay conexio, fetch lanza error
    try{
        //fetch hace la peticion HTTP a la direccion completa
        //await espera aqui hasta que el back reponda , luego guarda la respuesta
        respuesta = await fetch(API + ruta, { ...opciones, headers: encabezados});
    } catch {
        //si fetch falla, se lanza un error con un mensaje
        throw new Error("No se pudo conectar con el servidor. Revisa que el backend este encendido");
    }

    if(respuesta.status === 401 && ruta !== "/auth/login") {
        borrarSesion();
        window.location.replace("/login");
        throw new Error("Tu sesion termino. Inicia sesion de nuevo");
    }

    //la respuesta.ok es true si el codigo esta en 2XX
    if(!respuesta.ok) {
        //respuesta.estatus es el numero del codigo http
        let mensaje = "Error " + respuesta.status;

        //intenta leer el cuerpo de la respuesta como JSON
        try {
            //convierte un cuerpo json en un obj javascript
            const cuerpo = await respuesta.json();

            //si el objt trae propiedad mensaje, se usa ese texto en lugar del de respaldo
            if (cuerpo.mensaje) {
                mensaje = cuerpo.mensaje;
            }

        } catch {
            //el cuerpo no era json, no se hace nada y queda el mensaje de respaldo
        }
        throw  new Error(mensaje);
    }

    return respuesta.json();



}
