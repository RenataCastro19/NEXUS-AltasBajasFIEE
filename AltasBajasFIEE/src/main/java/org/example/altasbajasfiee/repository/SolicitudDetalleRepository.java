package org.example.altasbajasfiee.repository;

import org.example.altasbajasfiee.model.EstadoSolicitudDetalle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.example.altasbajasfiee.model.SolicitudDetalle;

import java.util.List;

public interface SolicitudDetalleRepository extends JpaRepository<SolicitudDetalle, Integer> {


    //el alumno ya pidio este grupo y la solicitud sigue pendiente no debe de poder pedirlo otra vez
    //EXISTE UNA SOLICITUD PENDIENTE DE ESTE ALUMNO PARA ESTE GRUPO?
    boolean existsBySolicitudTramiteAlumnoIdAlumnoAndGrupoIdGrupoAndEstado(
            Integer idAlumno, Integer idGrupo, EstadoSolicitudDetalle estado);


    //solicitudes de un alumno, mas recientes primero
    List<SolicitudDetalle> findBySolicitudTramiteAlumnoIdAlumnoOrderByIdSolicitudDetalleDesc(Integer idAlumno);

    //solicitudes en cierto estado, esto mas que nada para secretaría
    List<SolicitudDetalle> findByEstadoOrderByIdSolicitudDetalleAsc(EstadoSolicitudDetalle estado);

}
