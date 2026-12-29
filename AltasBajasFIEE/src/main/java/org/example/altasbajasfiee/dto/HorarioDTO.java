package org.example.altasbajasfiee.dto;

//objeto de el horario declarado completo que se le manda al alumno

import java.util.List;

public class HorarioDTO {

    private boolean confirmado;
    private Integer creditos;
    private List<MateriaHorarioDTO> materias;

    //recibe todos los datos para crear el objeto ya completo
    public HorarioDTO(boolean confirmado, Integer creditos, List<MateriaHorarioDTO> materias) {
        this.confirmado = confirmado;
        this.creditos = creditos;
        this.materias = materias;
    }

    public boolean isConfirmado() {
        return confirmado;
    }

    public Integer getCreditos() {
        return creditos;
    }

    public List<MateriaHorarioDTO> getMaterias() {
        return materias;
    }
}