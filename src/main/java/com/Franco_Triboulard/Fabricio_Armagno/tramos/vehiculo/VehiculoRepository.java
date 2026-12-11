package com.Franco_Triboulard.Fabricio_Armagno.tramos.vehiculo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface VehiculoRepository extends JpaRepository<Vehiculo, Long> {
    Optional<Vehiculo> findByTallerIdAndPatente(Long tallerId, String patente);
}
