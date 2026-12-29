package org.example.altasbajasfiee.dto;
import org.example.altasbajasfiee.model.MotivoCeroCreditos;

//obj que recibe el motivo al confirmar el horario; solo se usa si el alumno no tiene materias


public class ConfirmarHorarioDTO {

    //guarda el motivo; Spring convierte el texto del json ("UO", "OTRO"...) al valor del enum
    private MotivoCeroCreditos motivo;

    //constructor vacio para que Spring pueda crear el objeto
    public ConfirmarHorarioDTO() {
    }

    //devuelve el motivo
    public MotivoCeroCreditos getMotivo() {
        return motivo;
    }

    //Spring lo llama para guardar el motivo que viene en el json
    public void setMotivo(MotivoCeroCreditos motivo) {
        this.motivo = motivo;
    }
}