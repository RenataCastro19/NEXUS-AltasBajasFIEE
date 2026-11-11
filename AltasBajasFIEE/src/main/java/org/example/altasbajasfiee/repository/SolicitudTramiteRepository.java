package org.example.altasbajasfiee.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.example.altasbajasfiee.model.SolicitudTramite;

import java.util.Optional;


public interface SolicitudTramiteRepository extends JpaRepository<SolicitudTramite, Integer> {

    //busca el tramite del alumno en un periodo
    Optional<SolicitudTramite> findByAlumnoIdAlumnoAndPeriodoIdPeriodo(Integer idAlumno, Integer periodoId);


}
