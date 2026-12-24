package org.example.altasbajasfiee.dto;

/*
* este dto se usa para transportar los datos que llegan del registro
* React manda un JSON y Jackson lo convierte en este objeto
* */

public class RegistroDTO {

    private String matricula;
    private String nombre;
    private Integer idProgramaEducativo;
    private String contrasena;



    public RegistroDTO() {

    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Integer getIdProgramaEducativo() {
        return idProgramaEducativo;
    }

    public void setIdProgramaEducativo(Integer idProgramaEducativo) {
        this.idProgramaEducativo = idProgramaEducativo;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

}
