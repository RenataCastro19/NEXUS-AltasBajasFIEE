package org.example.altasbajasfiee.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "declaracionhorario", uniqueConstraints = @UniqueConstraint(columnNames = {"idalumno", "idperiodo"}))
public class DeclaracionHorario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "iddeclaracion")
    private Integer idDeclaracion;

    //alumno que confirmo su horario; LAZY: no carga al alumno hasta que se pida
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idalumno", nullable = false)
    private Alumno alumno;

    //periodo al que pertenece este horario
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idperiodo", nullable = false)
    private Periodo periodo;

    @Column(name = "fechaconfirmacion", nullable = false)
    private LocalDateTime fechaConfirmacion;

    @Enumerated(EnumType.STRING)
    @Column(name = "motivocerocreditos", length = 15)
    private MotivoCeroCreditos motivoCeroCreditos;

    @Column(name = "autorizadobloque1", nullable = false)
    private Boolean autorizadoBloque1 = false;

    public DeclaracionHorario(){
    }

    public Integer getIdDeclaracion() {
        return idDeclaracion;
    }

    public void setIdDeclaracion(Integer idDeclaracion) {
        this.idDeclaracion = idDeclaracion;
    }

    public Alumno getAlumno() {
        return alumno;
    }

    public void setAlumno(Alumno alumno) {
        this.alumno = alumno;
    }

    public Periodo getPeriodo() {
        return periodo;
    }

    public void setPeriodo(Periodo periodo) {
        this.periodo = periodo;
    }

    public LocalDateTime getFechaConfirmacion() {
        return fechaConfirmacion;
    }

    public void setFechaConfirmacion(LocalDateTime fechaConfirmacion) {
        this.fechaConfirmacion = fechaConfirmacion;
    }

    public MotivoCeroCreditos getMotivoCeroCreditos() {
        return motivoCeroCreditos;
    }

    public void setMotivoCeroCreditos(MotivoCeroCreditos motivoCeroCreditos) {
        this.motivoCeroCreditos = motivoCeroCreditos;
    }

    public Boolean getAutorizadoBloque1() {
        return autorizadoBloque1;
    }

    public void setAutorizadoBloque1(Boolean autorizadoBloque1) {
        this.autorizadoBloque1 = autorizadoBloque1;
    }
}