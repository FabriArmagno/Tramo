package com.Franco_Triboulard.Fabricio_Armagno.tramos.taller_productor;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.Productor;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller.Taller;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller_productor.enums.EstadoVinculo;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

/**
 * Vínculo entre un taller y un productor: "trabajamos juntos".
 * - Nace cuando el productor ACEPTA una Invitacion (antes no existe la fila).
 * - Hay una sola fila por taller + productor: si lo desvinculan y después acepta otra invitación, se reactiva.
 * - Solo el taller lo corta (desvincular). El productor no se desvincula solo.
 *
 * Sin setters: el estado solo cambia con desvincular() y reactivar().
 */
@Entity
@Table(name = "taller_productor",
        uniqueConstraints = @UniqueConstraint(name = "uk_taller_productor", columnNames = {"taller_id", "productor_id"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // lo necesita JPA; para crear usar activo()
public class TallerProductor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "taller_id", nullable = false)
    private Taller taller;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "productor_id", nullable = false)
    private Productor productor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoVinculo estadoVinculo;

    /** Cuándo empezó (o volvió a empezar) la relación. */
    @Column(name = "activado_en", nullable = false)
    private LocalDateTime activadoEn;

    /** Cuándo el taller cortó la relación. Null mientras está ACTIVO. */
    @Column(name = "desvinculado_en")
    private LocalDateTime desvinculadoEn;

    /** Vínculo nuevo, para cuando el productor acepta la primera invitación de este taller. */
    public static TallerProductor activo(Taller taller, Productor productor, LocalDateTime ahora) {
        TallerProductor vinculo = new TallerProductor();
        vinculo.taller = taller;
        vinculo.productor = productor;
        vinculo.estadoVinculo = EstadoVinculo.ACTIVO;
        vinculo.activadoEn = ahora;
        return vinculo;
    }

    public boolean estaActivo() {
        return estadoVinculo == EstadoVinculo.ACTIVO;
    }

    /** El taller corta la relación. Desde ahora no le puede asignar siniestros nuevos. */
    public void desvincular(LocalDateTime ahora) {
        if (!estaActivo()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El productor ya está desvinculado de tu taller");
        }
        this.estadoVinculo = EstadoVinculo.DESVINCULADO;
        this.desvinculadoEn = ahora;
    }

    /** El productor aceptó una invitación nueva después de haber sido desvinculado. */
    public void reactivar(LocalDateTime ahora) {
        if (estaActivo()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El productor ya está vinculado a tu taller");
        }
        this.estadoVinculo = EstadoVinculo.ACTIVO;
        this.activadoEn = ahora;
        this.desvinculadoEn = null;
    }
}
