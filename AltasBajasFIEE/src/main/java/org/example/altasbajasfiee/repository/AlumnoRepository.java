package org.example.altasbajasfiee.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.example.altasbajasfiee.model.Alumno;

import java.util.Optional;


public interface AlumnoRepository extends JpaRepository<Alumno, Integer> {

    Optional<Alumno> findByMatriculaAlumno(String matriculaAlumno);

}
