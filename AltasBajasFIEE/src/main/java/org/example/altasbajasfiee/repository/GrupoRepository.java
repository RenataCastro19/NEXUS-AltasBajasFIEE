package org.example.altasbajasfiee.repository;

import org.example.altasbajasfiee.model.Grupo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

//necesitamos los grupos de un periodo y los horarios de cada grupo
public interface GrupoRepository extends JpaRepository<Grupo, Integer> {

    //traemos todos los grupos de un periodo
    List<Grupo> findByPeriodoIdPeriodo(Integer idPeriodo);

    //busca un grupo por su NRC dentro de un periodo
    Optional<Grupo> findByNrcAndPeriodoIdPeriodo(String nrc, Integer idPeriodo);

    //revisa si el grupo nrc se ofrece a la carrera indicada
    @Query(value = "SELECT COUNT(*) > 0 FROM GrupoProgramaEducativo " +
    "WHERE IdGrupo = :idGrupo AND IdProgramaEducativo = :idPrograma",
    nativeQuery = true)

    boolean seOfreceACarrera(@Param("idGrupo") Integer idGrupo, @Param("idPrograma") Integer idPrograma);

    //grupos de un periodo que se ofrecen a una carrera, une grupo con grupoProgramaEducativo para que la bd filtre una sola consulta
    @Query(value = "SELECT g.* FROM Grupo g " +
            "JOIN GrupoProgramaEducativo gp ON gp.IdGrupo = g.IdGrupo " +
            "WHERE g.IdPeriodo = :idPeriodo AND gp.IdProgramaEducativo = :idPrograma " +
            "ORDER BY g.IdGrupo",
            nativeQuery = true)
    List<Grupo> ofertaDeCarrera(@Param("idPeriodo") Integer idPeriodo, @Param("idPrograma") Integer idPrograma);

}



