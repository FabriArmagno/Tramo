package com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SiniestroRepository extends JpaRepository<Siniestro, Long> {
    Optional<Siniestro> findByIdAndTallerId(Long id, Long tallerId);
    List<Siniestro> findByTallerIdOrderByFechaCreacionDesc(Long tallerId);
    boolean existsByIdAndTallerId(Long id, Long tallerId);
    boolean existsByTallerIdAndCompaniaIdAndNroSiniestro(Long tallerId, Long companiaId, String nroSiniestro);
}
