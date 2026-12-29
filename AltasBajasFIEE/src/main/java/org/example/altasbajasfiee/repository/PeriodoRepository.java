package org.example.altasbajasfiee.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.example.altasbajasfiee.model.Periodo;

import java.util.Optional;

public interface PeriodoRepository extends JpaRepository<Periodo, Integer> {

    //busca el periodo marcado como activo
    //optional pq podria no haber ninguno activo
    Optional<Periodo> findByActivoTrue();

}
