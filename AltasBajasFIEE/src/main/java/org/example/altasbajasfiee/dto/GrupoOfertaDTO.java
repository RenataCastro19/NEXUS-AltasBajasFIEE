package org.example.altasbajasfiee.dto;


import java.util.List;

public class GrupoOfertaDTO {
    private Integer idGrupo;
    private String nrc;
    private String nombreEE;
    private String nombreProfesor;
    private String salon;
    private Integer cupoMax;
    private List<String> horarios ;

    public GrupoOfertaDTO(Integer idGrupo, String nrc, String nombreEE, String nombreProfesor,
                          String salon, Integer cupoMax, List<String> horarios) {
        this.idGrupo = idGrupo;
        this.nrc = nrc;
        this.nombreEE = nombreEE;
        this.nombreProfesor = nombreProfesor;
        this.salon = salon;
        this.cupoMax = cupoMax;
        this.horarios = horarios;


    }

    public Integer getIdGrupo() {
        return idGrupo;
    }
    public void setIdGrupo(Integer idGrupo) {
        this.idGrupo = idGrupo;
    }

    public String getNrc() {
        return nrc;
    }
    public void setNrc(String nrc) {
        this.nrc = nrc;
    }

    public String getNombreEE() {
        return nombreEE;
    }

    public void setNombreEE(String nombreEE) {
        this.nombreEE = nombreEE;
    }

    public String getNombreProfesor() {
        return nombreProfesor;
    }
    public void setNombreProfesor(String nombreProfesor) {
        this.nombreProfesor = nombreProfesor;
    }

    public String getSalon() {
        return salon;
    }
    public void setSalon(String salon) {
        this.salon = salon;
    }
    public Integer getCupoMax() {
        return cupoMax;
    }
    public void setCupoMax(Integer cupoMax) {
        this.cupoMax = cupoMax;
    }

    public List<String> getHorarios() {
        return horarios;
    }

    public void setHorarios(List<String> horarios) {
        this.horarios = horarios;
    }


}
