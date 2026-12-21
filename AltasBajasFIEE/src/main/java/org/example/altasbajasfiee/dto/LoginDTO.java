package org.example.altasbajasfiee.dto;

//esto es lo que llega del formulario del login
public class LoginDTO {

    private String matricula;
    private String contrasena;

    public LoginDTO(){

    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }


    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }


}
