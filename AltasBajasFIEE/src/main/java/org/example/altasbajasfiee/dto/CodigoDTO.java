package org.example.altasbajasfiee.dto;

/*
* este dto transporta los datos para la pantalla de confirmacion de codigo,
* solo codigo y matricula porque no se guarda ni recuerda nada entre peticiones
* */

public class CodigoDTO {


    private String matricula;

    private String codigo;

    public CodigoDTO() {

    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }





}
