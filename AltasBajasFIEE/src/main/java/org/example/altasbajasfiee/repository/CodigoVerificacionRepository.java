package org.example.altasbajasfiee.repository;

import org.example.altasbajasfiee.model.CodigoVerificacion;
import org.example.altasbajasfiee.model.Proposito;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CodigoVerificacionRepository extends JpaRepository<CodigoVerificacion, Integer> {

    //se busca el codigo de la matricula para encontrar el proposito
    Optional<CodigoVerificacion> findByMatriculaAndProposito(String matricula, Proposito proposito);

    //borrar los codigos de una matricula y el proposito, al pedir el codigo nuevo el viejo
    // deja de servir, para que la persona solo tenga un codigo vigente
    void deleteByMatriculaAndProposito(String matricula, Proposito proposito);


}
