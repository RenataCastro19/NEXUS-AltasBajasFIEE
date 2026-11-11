package org.example.altasbajasfiee.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.example.altasbajasfiee.model.BloqueHorario;

import java.util.List;

public interface BloqueHorarioRepository extends JpaRepository<BloqueHorario, Integer> {

    List<BloqueHorario> findByGrupoIdGrupo(Integer idGrupo);

}
