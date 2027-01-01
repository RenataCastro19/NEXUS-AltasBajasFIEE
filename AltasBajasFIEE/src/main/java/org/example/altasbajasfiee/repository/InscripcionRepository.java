package org.example.altasbajasfiee.repository;

import org.example.altasbajasfiee.model.EstadoInscripcion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.example.altasbajasfiee.model.Inscripcion;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;


public interface InscripcionRepository extends JpaRepository<Inscripcion, Integer> {
    //hay cupo en el grupo
    //cuenta las inscripcion de un gruo por cierto estado
    long countByGrupoIdGrupoAndEstado(Integer idGrupo, EstadoInscripcion estado);


    //el alumno ya tiene la materia aprobada o la esta cursando?
    //devuelve true si el alumno tiene alguna inscripcion de esa materia en alguno de los estados indicados
    @Query("SELECT CASE WHEN COUNT(i) > 0 THEN true ELSE false END " +
            "FROM Inscripcion i " +
            "WHERE i.alumno.idAlumno = :idAlumno " +         //solo al inscripicones de ese alumno
            "AND i.grupo.experienciaEducativa.idEE = :idEE " +       //se obtiene la materia
            "AND i.estado IN :estados")
    boolean tieneMateria(@Param("idAlumno") Integer idAlumno,
                         @Param("idEE") Integer idEE,
                         @Param("estados")List<EstadoInscripcion> estados);


    //inscripciones declaradas por un alumno en un periodo
    List<Inscripcion> findByAlumnoIdAlumnoAndGrupoPeriodoIdPeriodoAndDeclaradaTrue(Integer idAlumno, Integer idPeriodo);

    //inscripcion de un alumno en un periodo con cierto estado
    List<Inscripcion> findByAlumnoIdAlumnoAndGrupoPeriodoIdPeriodoAndEstado(Integer alumnoIdAlumno, Integer grupoPeriodoIdPeriodo, EstadoInscripcion estado);


}
