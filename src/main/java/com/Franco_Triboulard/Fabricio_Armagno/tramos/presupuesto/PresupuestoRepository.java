package com.Franco_Triboulard.Fabricio_Armagno.tramos.presupuesto;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.presupuesto.enums.TipoPresupuesto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PresupuestoRepository extends JpaRepository<Presupuesto, Long> {
    Optional<Presupuesto> findByIdAndTipoPresupuestoAndSiniestroTallerId(Long id, TipoPresupuesto tipo, Long tallerId);
}
