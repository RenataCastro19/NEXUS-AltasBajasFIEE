package org.example.altasbajasfiee.repository;

import org.example.altasbajasfiee.model.Grupo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

//necesitamos los grupos de un periodo y los horarios de cada grupo

public interface GrupoRepository extends JpaRepository<Grupo, Integer> {

    //traemos todos los grupos de un periodo
    List<Grupo> findByPeriodoIdPeriodo(Integer idPeriodo);





}



