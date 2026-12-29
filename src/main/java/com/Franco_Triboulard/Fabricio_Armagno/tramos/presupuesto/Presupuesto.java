package com.Franco_Triboulard.Fabricio_Armagno.tramos.presupuesto;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.presupuesto.enums.EstadoPresupuesto;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.presupuesto.enums.TipoPresupuesto;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.Siniestro;
import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Data
public class Presupuesto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "siniestro_id", nullable = false)
    private Siniestro siniestro;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoPresupuesto tipoPresupuesto;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoPresupuesto estadoPresupuesto;

    // Datos según el paso (quedan null cuando no corresponden)
    @Column(name = "monto_presupuestado", precision = 14, scale = 2)
    private BigDecimal montoPresupuestado;   // Orden solicitada / Ampliación

    @Column(name = "monto_franquicia", precision = 14, scale = 2)
    private BigDecimal montoFranquicia;      // Orden solicitada

    @Column(name = "motivo_rechazo", length = 300)
    private String motivoRechazo;            // Orden rechazada

    private LocalDate enviadoEn;
    private LocalDate respondidoEn;

    /** Presupuesto mandado a la compañía, a la espera de respuesta. Sin fecha de envío, se toma hoy. */
    public static Presupuesto enviado(TipoPresupuesto tipo, BigDecimal monto, BigDecimal franquicia, LocalDate enviadoEn) {
        Presupuesto p = new Presupuesto();
        p.tipoPresupuesto = tipo;
        p.estadoPresupuesto = EstadoPresupuesto.ENVIADO;
        p.montoPresupuestado = monto;
        p.montoFranquicia = franquicia;
        p.enviadoEn = enviadoEn != null ? enviadoEn : LocalDate.now();
        return p;
    }

    public void aprobar() {
        estadoPresupuesto = EstadoPresupuesto.APROBADO;
        respondidoEn = LocalDate.now();
    }

    public void rechazar(String motivo) {
        estadoPresupuesto = EstadoPresupuesto.RECHAZADO;
        motivoRechazo = motivo.trim();
        respondidoEn = LocalDate.now();
    }
}
