package com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.dto.SiniestroResponse;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SiniestroRepository extends JpaRepository<Siniestro, Long> {
    /**
     * Todos los siniestros de un taller, del más nuevo al más viejo.
     * El EntityGraph trae en la misma consulta lo que usa SiniestroMapper.toResponse
     * (compañía, vehículo, productor y su usuario); sin él habría una consulta extra por cada siniestro.
     */
    @EntityGraph(attributePaths = {"compania", "vehiculo", "productor", "productor.usuario"})
    List<Siniestro> findByTallerIdOrderByFechaCreacionDesc(Long tallerId);

    @EntityGraph(attributePaths = {"compania", "vehiculo", "productor"})
    List<Siniestro>findByProductorIdOrderByFechaCreacionDesc(Long productorId);

    Optional<Siniestro> findByIdAndTallerId(Long siniestroId, Long tallerId);
    Optional<Siniestro> findByIdAndProductorId(Long siniestroId, Long productorId);

    boolean existsByTallerIdAndCompaniaIdAndNroSiniestro(Long tallerId, Long companiaId, String nroSiniestro);
}
