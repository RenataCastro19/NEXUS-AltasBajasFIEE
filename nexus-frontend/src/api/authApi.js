

/* peticiones a las rutas publicas de /auth del backend, son las que se usan sin sesion
* el front envia la peticion al back
* */


import { pedir } from "./cliente.js";
//funcion que exportamos para que PantallaLogin la use
export function iniciarSesion(matricula, contrasena) {

    return pedir("/auth/login",{
        //post pq el login manda datos en el cuerpo de la peticion
        method:"POST",
        //avisa al backend que el cuerpo viene en formato JSON
        headers : { "Content-Type" : "application/json"},
        //JSON.stringify convierte el obj de js en json para poder enviarlo
        body:JSON.stringify({matricula: matricula, contrasena: contrasena}),
    });
}


export function obtenerCarreras() {
    return pedir("/auth/registro/carreras");
}


export function registrar(matricula, nombre, idProgramaEducativo, contrasena){
    return pedir("/auth/registro", {
        method: "POST",
        headers:{"Content-Type":"application/json"},
        body:JSON.stringify({matricula: matricula, nombre:nombre, idProgramaEducativo: idProgramaEducativo, contrasena: contrasena}),
    });
}


export function confirmarCodigo(matricula, codigo){
    return pedir("/auth/registro/confirmar", {
        method:"POST",
        headers:{"Content-Type":"application/json"},
        body:JSON.stringify({matricula:matricula, codigo:codigo}),
    });
}



export function reenviarCodigo(matricula){
    return pedir("/auth/registro/reenviar", {
        method:"POST",
        headers:{"Content-Type":"application/json"},
        body:JSON.stringify({matricula:matricula}),
    });
}


