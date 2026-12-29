package com.Franco_Triboulard.Fabricio_Armagno.tramos.movimiento;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.Siniestro;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.enums.EstadoSiniestro;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.usuario.Usuario;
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

    /** Quién lo registró. Obligatorio desde el código; en la base es nullable por las filas anteriores a este campo. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    private Usuario autor;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private EstadoSiniestro estado;

    @Column(length = 1000)
    private String observacion;

    /** Qué falta cuando los repuestos llegaron en parte. */
    @Column(name = "repuestos_faltantes", length = 300)
    private String repuestosFaltantes;

    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime fechaHora;

    @PrePersist
    void prePersist() {
        if (fechaHora == null) fechaHora = LocalDateTime.now();
    }

}
