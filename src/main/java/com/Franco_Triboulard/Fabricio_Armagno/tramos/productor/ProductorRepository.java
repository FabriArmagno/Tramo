package com.Franco_Triboulard.Fabricio_Armagno.tramos.productor;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProductorRepository extends JpaRepository<Productor, Long> {

    /** Trae también el usuario (nombre, apellido, email) para armar la respuesta sin otra consulta. */
    @EntityGraph(attributePaths = "usuario")
    Optional<Productor> findByNroMatricula(String nroMatricula);

    boolean existsByNroMatricula(String nroMatricula);
}
