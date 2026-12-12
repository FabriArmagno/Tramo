package com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SiniestroRepository extends JpaRepository<Siniestro, Long> {
    Optional<Siniestro> findByIdAndTallerId(Long id, Long tallerId);

    /**
     * Todos los siniestros de un taller, del más nuevo al más viejo.
     * El EntityGraph trae en la misma consulta lo que usa SiniestroMapper.toResponse
     * (compañía, vehículo, productor y su usuario); sin él habría una consulta extra por cada siniestro.
     */
    @EntityGraph(attributePaths = {"compania", "vehiculo", "productor", "productor.usuario"})
    List<Siniestro> findByTallerIdOrderByFechaCreacionDesc(Long tallerId);

    boolean existsByIdAndTallerId(Long id, Long tallerId);
    boolean existsByTallerIdAndCompaniaIdAndNroSiniestro(Long tallerId, Long companiaId, String nroSiniestro);
}
