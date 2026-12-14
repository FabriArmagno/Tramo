package com.Franco_Triboulard.Fabricio_Armagno.tramos.taller_productor;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.Productor;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller.Taller;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller_productor.enums.EstadoVinculo;
import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@Entity
@Table(name = "taller_productor",
        uniqueConstraints = @UniqueConstraint(name = "uk_taller_productor", columnNames = {"taller_id", "productor_id"}))
@Getter
@Setter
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

    @Column(nullable = false)
    private LocalDateTime invitadoEn;

    @Column(name = "activado_en")
    private LocalDateTime activadoEn;

    @Column(name = "desvinculado_en")
    private LocalDateTime desvinculadoEn;

    @Column(name = "rechazado_en")
    private LocalDateTime rechazadoEn;

    // ---------- Transiciones que hace el productor ----------
    // Solo se puede responder una invitación pendiente (INVITADO). Cualquier otro estado: 409.

    /** El productor acepta la invitación: desde ahora el taller le puede asignar siniestros. */
    public void aceptar() {
        exigirInvitacionPendiente("aceptar");
        this.estadoVinculo = EstadoVinculo.ACTIVO;
        this.activadoEn = LocalDateTime.now();
    }

    /** El productor rechaza la invitación. La fila no se borra: el taller ve que la rechazó y puede volver a invitarlo. */
    public void rechazar() {
        exigirInvitacionPendiente("rechazar");
        this.estadoVinculo = EstadoVinculo.RECHAZADO;
        this.rechazadoEn = LocalDateTime.now();
    }

    private void exigirInvitacionPendiente(String accion) {
        if (estadoVinculo != EstadoVinculo.INVITADO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No hay una invitación pendiente para " + accion + " (estado actual: " + estadoVinculo + ")");
        }
    }
}
