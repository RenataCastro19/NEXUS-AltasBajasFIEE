package org.example.altasbajasfiee.service;


import org.example.altasbajasfiee.dto.GrupoOfertaDTO;
import org.example.altasbajasfiee.model.BloqueHorario;
import org.example.altasbajasfiee.model.Grupo;
import org.example.altasbajasfiee.repository.BloqueHorarioRepository;
import org.example.altasbajasfiee.repository.GrupoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
/*
* arma la oferta de grupos de un perioso para que el estudiante elija
* pide lso grupos al repository, busca los horarios de cada uno y los convierte en GrupoOfertaDTO
* es de solo lectura no modifica nada de la bd
* */

@Service
public class OfertaService {

    @Autowired
    private GrupoRepository grupoRepository;

    @Autowired
    private BloqueHorarioRepository bloqueHorarioRepository;


    @Transactional(readOnly = true)
    public List<GrupoOfertaDTO> obtenerOferta(Integer idPeriodo){

        List<Grupo> grupos = grupoRepository.findByPeriodoIdPeriodo(idPeriodo);

        //lista vacia donde se ira guardando un DTO por cada grupo
        List<GrupoOfertaDTO> oferta = new ArrayList<>();

        for (Grupo grupo : grupos) {
            List<BloqueHorario> bloques = bloqueHorarioRepository.findByGrupoIdGrupo(grupo.getIdGrupo());

            List<String> horarios = new ArrayList<>();

            for(BloqueHorario bloque: bloques){
                String texto = bloque.getDia().getNombre() + " " + bloque.getHoraInicio() + "-" + bloque.getHoraFin();

                horarios.add(texto);

            }

            GrupoOfertaDTO dto = new GrupoOfertaDTO(
                    grupo.getIdGrupo(),                                 // id del grupo
                    grupo.getNrc(),                                     // NRC
                    grupo.getExperienciaEducativa().getNombreEE(),      // nombre de la materia
                    grupo.getProfesor().getNombreUsuario(),             // nombre del profesor
                    grupo.getSalon(),                                   // salón
                    grupo.getCupoMax(),                                 // cupo
                    horarios
            );
            oferta.add(dto);
        }
        return oferta;

    }


}


















