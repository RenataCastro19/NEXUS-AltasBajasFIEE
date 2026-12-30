package org.example.altasbajasfiee.dto;

//este es el obj de una materia del horario declarado, como la ve el alumno en su pantalla

import java.util.List;

public class MateriaHorarioDTO {

    private Integer idInscripcion;
    private String nrc;
    private String materia;
    private String profesor;
    private String salon;
    private List<String> horario;
    private Integer creditos;

    //recibe todos los datos para crear el objeto ya completo
    public MateriaHorarioDTO(Integer idInscripcion, String nrc, String materia, String profesor, String salon,
                             List<String> horario, Integer creditos) {
        this.idInscripcion = idInscripcion;
        this.nrc = nrc;
        this.materia = materia;
        this.profesor=profesor;
        this.salon=salon;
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

    public String getProfesor() {
        return profesor;
    }

    public String getSalon() {
        return salon;
    }

    public List<String> getHorario() {
        return horario;
    }

    public Integer getCreditos() {
        return creditos;
    }
}