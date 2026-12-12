package com.Franco_Triboulard.Fabricio_Armagno.tramos.taller_productor;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller_productor.enums.EstadoVinculo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TallerProductorRepository extends JpaRepository<TallerProductor,Long> {
    // En un TallerProductorRepository (todavía no existe):
    boolean existsByTallerIdAndProductorIdAndEstadoVinculo(Long tallerId, Long productorId, EstadoVinculo estado);
    Optional<TallerProductor> findByTallerIdAndProductorId(Long tallerId, Long productorId);
}
