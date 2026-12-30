package com.Franco_Triboulard.Fabricio_Armagno.tramos.trabajoAparte;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TrabajoAparteRepository extends JpaRepository<TrabajoAparte, Long> {
    Optional<TrabajoAparte> findByIdAndSiniestroTallerId(Long id, Long tallerId);
}
