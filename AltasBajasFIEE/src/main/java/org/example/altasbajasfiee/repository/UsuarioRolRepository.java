package org.example.altasbajasfiee.repository;

import org.example.altasbajasfiee.model.UsuarioRol;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRolRepository extends JpaRepository<UsuarioRol, Integer> {

    // este usuario tiene rol de secretario?
    boolean existsByUsuarioIdUsuarioAndRolNombreRol(Integer usuarioId, String nombre);


}
