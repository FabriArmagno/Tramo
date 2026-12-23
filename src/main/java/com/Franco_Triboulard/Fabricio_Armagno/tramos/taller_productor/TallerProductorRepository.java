package com.Franco_Triboulard.Fabricio_Armagno.tramos.taller_productor;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.Productor;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller_productor.enums.EstadoVinculo;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TallerProductorRepository extends JpaRepository<TallerProductor,Long> {
    Optional<TallerProductor> findByTallerIdAndProductorId(Long tallerId, Long productorId);

    /** Devuelte el productor activo del taller */
    @Query("""
    SELECT tp.productor FROM TallerProductor tp
    WHERE tp.taller.id=:tallerId AND tp.productor.id=:productorId
    AND tp.estadoVinculo = EstadoVinculo.ACTIVO
    """)
    Optional<Productor>findProductorActivo(Long tallerId, Long productorId);

    /** Devuelve los productores de un taller segun el estado */
    @Query("""
    SELECT tp.productor FROM TallerProductor tp
        WHERE tp.taller.id=:tallerId AND tp.estadoVinculo=:estado
        ORDER BY tp.productor.usuario.apellido, tp.productor.usuario.nombre
    """)
    List<Productor>findProductoresPorTallerYEstado(Long tallerId, EstadoVinculo estado);

    /** Invitaciones del productor en un estado. Trae también el taller para mostrar su nombre sin otra consulta por fila. */
    @EntityGraph(attributePaths = "taller")
    List<TallerProductor> findByProductorIdAndEstadoVinculoOrderByInvitadoEnDesc(Long productorId, EstadoVinculo estado);
}
