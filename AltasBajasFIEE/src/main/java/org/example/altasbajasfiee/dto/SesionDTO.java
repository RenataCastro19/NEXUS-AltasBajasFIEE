package org.example.altasbajasfiee.dto;

//esto es lo que el backend responde si el login es correcto
public class SesionDTO {

    private String token;
    private String tipo;
    private Integer id;
    private String nombre;

    public SesionDTO(String token, String tipo, Integer id, String nombre) {
        this.token = token;
        this.tipo = tipo;
        this.id = id;
        this.nombre = nombre;
    }

    public String getToken() {
        return token;
    }

    public String getTipo() {
        return tipo;
    }

    public Integer getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }







}
