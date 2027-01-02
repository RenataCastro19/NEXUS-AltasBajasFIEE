package org.example.altasbajasfiee.dto;

import org.example.altasbajasfiee.model.SolicitudDetalle;
import java.time.LocalDate;

//
public class SolicitudDetalleDTO {

    //propiedades del json que va a recibir el React
    public Integer idSolicitudDetalle;
    public Integer idAlumno;
    private String nombreAlumno;
    private String matricula;
    private Integer idGrupo;
    private String nrc;
    private String nombreEE;
    private String tipoSolicitud;
    private String estado;
    private LocalDate fechaSolicitud;
    private LocalDate fechaSolucion;

    //CONSTRUCTOR convierte la entidad en dto
    //se recibe a entidad completa y copia a los campos solo lo necesario
    public SolicitudDetalleDTO(SolicitudDetalle d){
        this.idSolicitudDetalle = d.getIdSolicitudDetalle();
        this.idAlumno= d.getSolicitudTramite().getAlumno().getIdAlumno();
        this.nombreAlumno=d.getSolicitudTramite().getAlumno().getNombreAlumno();
        this.matricula =d.getSolicitudTramite().getAlumno().getMatriculaAlumno();
        this.idGrupo=d.getGrupo().getIdGrupo();
        this.nrc=d.getGrupo().getNrc();
        this.nombreEE=d.getGrupo().getExperienciaEducativa().getNombreEE();
        this.tipoSolicitud=d.getTipoSolicitud().name();
        this.estado=d.getEstado().name();
        this.fechaSolicitud=d.getSolicitudTramite().getFechaSolicitud();
        this.fechaSolucion= d.getFechaSolucion();

    }

    public Integer getIdSolicitudDetalle(){
        return idSolicitudDetalle;
    }
    public Integer getIdAlumno(){
        return idAlumno;
    }

    public String getNombreAlumno(){
        return nombreAlumno;
    }
    public Integer getIdGrupo(){
        return idGrupo;
    }

    public String getNrc(){
        return nrc;
    }
    public String getNombreEE(){
        return nombreEE;
    }
    public String getTipoSolicitud(){
        return tipoSolicitud;
    }
    public String getEstado(){
        return estado;
    }
    public LocalDate getFechaSolicitud(){
        return fechaSolicitud;
    }
    public LocalDate getFechaSolucion(){
        return fechaSolucion;
    }

    public String getMatricula(){
        return matricula;
    }



}
