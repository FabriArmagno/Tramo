package com.Franco_Triboulard.Fabricio_Armagno.tramos.trabajoAparte;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.Siniestro;
import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;

@Entity
@Data
public class TrabajoAparte {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "siniestro_id", nullable = false)
    private Siniestro siniestro;

    @Column(nullable = false, length = 200)
    private String descripcion;

    @Column(precision = 14, scale = 2)
    private BigDecimal monto;
}
