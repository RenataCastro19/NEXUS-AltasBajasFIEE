package org.example.altasbajasfiee.service;


import org.example.altasbajasfiee.dto.GrupoOfertaDTO;
import org.example.altasbajasfiee.service.*;
import org.example.altasbajasfiee.model.*;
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

    @Autowired
    private PeriodoService periodoService;

    @Autowired
     private AlumnoService alumnoService;


    @Transactional(readOnly = true)
    public List<GrupoOfertaDTO> obtenerOferta(Integer idPeriodo) {
        //pide loss grupos del periodo y los convierte en dto
        return convertir(grupoRepository.findByPeriodoIdPeriodo(idPeriodo));
    }

    //grupos del periodo activo que se ofrecen a la carrera del alumno
    @Transactional(readOnly = true)
    public List<GrupoOfertaDTO> ofertaParaAlumnos(Integer idAlumno) {
        //saca el periodo activo y busca el alumno que viene del token
        Periodo periodo= periodoService.periodoActivo();
        Alumno alumno= alumnoService.buscarPorId(idAlumno);
        //saca el id e la carrera del alumno y pide a la bd solo los grupos de ese periodo que se ofrece a la carrera
        Integer idPrograma = alumno.getProgramaEducativo().getIdProgramaEducativo();
        List<Grupo> grupos= grupoRepository.ofertaDeCarrera(periodo.getIdPeriodo(), idPrograma);
        //convertir los grupos en dto con su horario en texto y los regresa
        return convertir(grupos);

    }

    //convertir una lista de grupos en la lista de dto que ve el alumno
    private List<GrupoOfertaDTO> convertir(List<Grupo> grupos) {
        //lista vacia donde se ira guardando un dto por cada grupo
        List<GrupoOfertaDTO> oferta = new ArrayList<>();

        for (Grupo grupo : grupos) {
            List<BloqueHorario> bloques = bloqueHorarioRepository.findByGrupoIdGrupo(grupo.getIdGrupo());
            //Convierte cada bloque en texto
            List<String> horarios = new ArrayList<>();

            for(BloqueHorario bloque: bloques){

                horarios.add(bloque.getDia().getNombre() + " " + bloque.getHoraInicio() + "-" + bloque.getHoraFin());

            }

            oferta.add(new GrupoOfertaDTO(
                    grupo.getIdGrupo(),                                 // id del grupo
                    grupo.getNrc(),                                     // NRC
                    grupo.getExperienciaEducativa().getNombreEE(),      // nombre de la materia
                    grupo.getProfesor().getNombreUsuario(),             // nombre del profesor
                    grupo.getSalon(),                                   // salón
                    grupo.getCupoMax(),                                 // cupo
                    horarios
            ));
        }
        return oferta;

    }


}


















