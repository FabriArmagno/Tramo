package com.Franco_Triboulard.Fabricio_Armagno.tramos.vehiculo;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller.Taller;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Cada taller tiene su propio registro del vehículo: si el mismo auto pasa por dos talleres,
 * hay dos filas con la misma patente, una por taller. La patente es única dentro de cada taller.
 */
@Entity
@Table(name = "vehiculo",
        uniqueConstraints = @UniqueConstraint(name = "uk_vehiculo_taller_patente", columnNames = {"taller_id", "patente"}))
@Getter
@Setter
@NoArgsConstructor
public class Vehiculo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 7)
    private String patente;

    private String marca;

    private String modelo;

    private Integer anio;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "taller_id", nullable = false)
    private Taller taller;

}
