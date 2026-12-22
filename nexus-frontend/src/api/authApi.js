

/*
* aqui contiene la peticion de inicio de sesion.
* habla con el endpoint de login del backend, el unico que lo hace
*
* manda un json con la matricula y la contraseña
*
* primero la usa PantallaLogin.jsx cuando el usuario da en iniciar sesion, de ahi se llama a POST del back y usar el metodo
* pedir() de cliente.js que hace la peticion real con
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