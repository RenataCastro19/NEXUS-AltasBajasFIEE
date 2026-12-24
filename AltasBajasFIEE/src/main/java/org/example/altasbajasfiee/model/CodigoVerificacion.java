package org.example.altasbajasfiee.model;


/*
* esto se hizo para que guarde los codigo de 6 digitos que se envian al correo institucional
* -en el registro miestras el alumno no confirma su codigo y sus datos, espera aqui, cuando se confirma
* se crea el alumno con los datos y entonces el codigo se borra.
* - en recuperar solo usa la matricula, codigo, fechas e intentos
*
* */


import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "codigoverificacion")
public class CodigoVerificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)

    @Column(name="idcodigo")
    private Integer idCodigo;

    @Column(name = "matricula", length = 9, nullable = false)
    private String matricula;

    @Enumerated(EnumType.STRING)
    @Column(name = "proposito", length = 15, nullable = false)
    private Proposito proposito;

    @Column(name = "codigohash", length = 100, nullable = false)
    private String codigoHash;

    @Column(name = "nombrealumno", length = 200)
    private String nombreAlumno;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idprogramaeducativo")
    private ProgramaEducativo programaEducativo;

    @Column(name = "contrasenahash", length = 100)
    private String contrasenaHash;

    @Column(name = "fechacreacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fechaexpira", nullable = false)
    private LocalDateTime fechaExpira;

    @Column(name = "intentos", nullable = false)
    private Integer intentos;

    public CodigoVerificacion() {}

    public Integer getIdCodigo() {
        return idCodigo;
    }

    public void setIdCodigo(Integer idCodigo) {
        this.idCodigo = idCodigo;
    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public Proposito getProposito() {
        return proposito;
    }

    public void setProposito(Proposito proposito) {
        this.proposito = proposito;
    }

    public String getCodigoHash() {
        return codigoHash;
    }

    public void setCodigoHash(String codigoHash) {
        this.codigoHash = codigoHash;
    }

    public String getNombreAlumno() {
        return nombreAlumno;
    }

    public void setNombreAlumno(String nombreAlumno) {
        this.nombreAlumno = nombreAlumno;
    }

    public ProgramaEducativo getProgramaEducativo() {
        return programaEducativo;
    }

    public void setProgramaEducativo(ProgramaEducativo programaEducativo) {
        this.programaEducativo = programaEducativo;
    }

    public String getContrasenaHash() {
        return contrasenaHash;
    }

    public void setContrasenaHash(String contrasenaHash) {
        this.contrasenaHash = contrasenaHash;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public LocalDateTime getFechaExpira() {
        return fechaExpira;
    }

    public void setFechaExpira(LocalDateTime fechaExpira) {
        this.fechaExpira = fechaExpira;
    }

    public Integer getIntentos() {
        return intentos;
    }

    public void setIntentos(Integer intentos) {
        this.intentos = intentos;
    }
}

