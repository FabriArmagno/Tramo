package com.Franco_Triboulard.Fabricio_Armagno.tramos.movimiento;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.Siniestro;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.enums.EstadoSiniestro;
import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/*Registra cambio de estados, lo ve el productor y taller*/
@Entity
@Data
public class Movimiento {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "siniestro_id", nullable = false)
    private Siniestro siniestro;

    /** Null si es solo una observación sin cambio de estado. */
    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private EstadoSiniestro estado;

    @Column(length = 1000)
    private String observacion;

    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime fechaHora;

    // Datos según el paso (quedan null cuando no corresponden)
    @Column(name = "monto_presupuestado", precision = 14, scale = 2)
    private BigDecimal montoPresupuestado;   // Orden solicitada / Ampliación

    @Column(name = "monto_franquicia", precision = 14, scale = 2)
    private BigDecimal montoFranquicia;      // Orden solicitada

    @Column(name = "motivo_rechazo", length = 300)
    private String motivoRechazo;            // Orden rechazada

    @PrePersist
    void prePersist() {
        if (fechaHora == null) fechaHora = LocalDateTime.now();
    }

}
