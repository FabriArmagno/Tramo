package com.Franco_Triboulard.Fabricio_Armagno.tramos.taller_productor;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller_productor.enums.EstadoVinculo;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TallerProductorRepository extends JpaRepository<TallerProductor,Long> {
    boolean existsByTallerIdAndProductorIdAndEstadoVinculo(Long tallerId, Long productorId, EstadoVinculo estado);
    Optional<TallerProductor> findByTallerIdAndProductorId(Long tallerId, Long productorId);

    /** Invitaciones del productor en un estado. Trae también el taller para mostrar su nombre sin otra consulta por fila. */
    @EntityGraph(attributePaths = "taller")
    List<TallerProductor> findByProductorIdAndEstadoVinculoOrderByInvitadoEnDesc(Long productorId, EstadoVinculo estado);
}
