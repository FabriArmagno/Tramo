package com.Franco_Triboulard.Fabricio_Armagno.tramos.turno;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TurnoRepository extends JpaRepository<Turno, Integer> {

    @Query(
            "SELECT t from Turno t JOIN FETCH t.siniestro s " +
                    "JOIN FETCH s.vehiculo " +
                    "WHERE s.taller.id=:tallerId AND t.fecha BETWEEN :desde AND :hasta " +
                    "ORDER BY t.fecha, t.hora"
    )
    List<Turno> turnosPorTaller(Long tallerId, LocalDate desde, LocalDate hasta);
}
