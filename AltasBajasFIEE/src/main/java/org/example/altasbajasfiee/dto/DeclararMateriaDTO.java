package org.example.altasbajasfiee.dto;

//objeto que recibe el NRC que el alumno escribe para agregar una materia a su horario

public class DeclararMateriaDTO {

    //guarda el nrc que escribio el alumno
    private String nrc;

    //constructor vacio: Spring lo usa para crear el objeto y luego llenarlo con el json
    public DeclararMateriaDTO() {
    }

    //devuelve el nrc
    public String getNrc() {
        return nrc;
    }

    //Spring lo llama para guardar el nrc que viene en el json
    public void setNrc(String nrc) {
        this.nrc = nrc;
    }
}