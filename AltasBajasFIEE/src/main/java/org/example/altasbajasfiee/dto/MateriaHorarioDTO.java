package org.example.altasbajasfiee.dto;

//este es el obj de una materia del horario declarado, como la ve el alumno en su pantalla

import java.util.List;

public class MateriaHorarioDTO {

    private Integer idInscripcion;
    private String nrc;
    private String materia;
    private List<String> horario;
    private Integer creditos;

    //recibe todos los datos para crear el objeto ya completo
    public MateriaHorarioDTO(Integer idInscripcion, String nrc, String materia, List<String> horario, Integer creditos) {
        this.idInscripcion = idInscripcion;
        this.nrc = nrc;
        this.materia = materia;
        this.horario = horario;
        this.creditos = creditos;
    }

    public Integer getIdInscripcion() {
        return idInscripcion;
    }

    public String getNrc() {
        return nrc;
    }

    public String getMateria() {
        return materia;
    }

    public List<String> getHorario() {
        return horario;
    }

    public Integer getCreditos() {
        return creditos;
    }
}