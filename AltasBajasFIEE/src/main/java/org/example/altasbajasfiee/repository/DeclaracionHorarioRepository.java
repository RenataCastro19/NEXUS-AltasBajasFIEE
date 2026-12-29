package org.example.altasbajasfiee.repository;

import org.example.altasbajasfiee.model.DeclaracionHorario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DeclaracionHorarioRepository extends JpaRepository<DeclaracionHorario, Integer> {

    //la declaracion de un alumno en un periodo
    Optional<DeclaracionHorario> findByAlumnoIdAlumnoAndPeriodoIdPeriodo(Integer idAlumno, Integer idPeriodo);

}
