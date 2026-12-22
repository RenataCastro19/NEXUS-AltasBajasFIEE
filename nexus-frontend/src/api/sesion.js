/*
* este guarda, lee y borra la sesion en el sessionStorage del navegador
* sesionStorage borra al cerrar las pestaññas o el navegador
* nunca se guarda la contraseña
*
* TODO USA TRY CATCH
*    En algunos modos del navegador el almacenamiento está bloqueado y lanza un error.

* * */

//como se guarda la sesion dentro de sessionStorage
const CLAVE = "nexus_sesion"

//guarda la sesion con JSON.stringify guarda el tecto pq convierte de obj a texto
export function guardarSesion(sesion){
    try{
        sessionStorage.setItem(CLAVE, JSON.stringify(sesion));
    } catch {
        //pq si el navegador bloquea el almacenamiento, la sesion vive solo en memoria
    }
}

//lee la sesion guardad, devuelve el obj, o null si no hay sesion
export function leerSesion() {
    try{
        const texto = sessionStorage.getItem(CLAVE);
        //el JSON.parse convierte el texto de vuelta en obj
        return texto ? JSON.parse(texto) : null;

    }catch {
        return null;
    }
}

//borra la sesion al cerrar sesion o cuando el token de la sesion ya no sirve
export function borrarSesion(){
    try{
        sessionStorage.removeItem(CLAVE);
    }catch {
        //almacenamiento bloqueado, no hay nada que borrar
    }
}








