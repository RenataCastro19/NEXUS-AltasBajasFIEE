package org.example.altasbajasfiee.seguridad;

/*aqui los datos de quien hizo la peticion, sacados de su token.
Es un record de java
* */


/*
Un record clase solo de datos, no se pueden cambiar después de crearla
//por cada campo Java crea solo un método para leerlo, con el mismo nombre
* */
public record UsuarioSesion(Integer id, String tipo, String nombre) {
}
