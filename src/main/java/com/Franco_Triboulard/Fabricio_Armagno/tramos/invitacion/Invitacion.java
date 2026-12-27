package com.Franco_Triboulard.Fabricio_Armagno.tramos.invitacion;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.Productor;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller.Taller;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.invitacion.enums.EstadoInvitacion;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.usuario.Usuario;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.LocalDateTime;

@Entity
@Table(name = "invitacion",
        indexes = {
                @Index(name = "idx_invitacion_productor_estado", columnList = "productor_id, estado"),
                @Index(name = "idx_invitacion_taller_productor", columnList = "taller_id, productor_id")
        })
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // lo necesita JPA; para crear usar nueva()
public class Invitacion {

    /** Cuánto tiempo tiene el productor para responder. */
    public static final Duration VIGENCIA = Duration.ofDays(7);

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "taller_id", nullable = false)
    private Taller taller;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "productor_id", nullable = false)
    private Productor productor;

    /** El ADMIN que mandó la invitación. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "invitada_por_id", nullable = false)
    private Usuario invitadoPor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoInvitacion estado;

    @Column(name = "creada_en", nullable = false)
    private LocalDateTime creadaEn;

    @Column(name = "expira_en", nullable = false)
    private LocalDateTime expiraEn;

    /** Cuándo aceptó o rechazó. Null mientras está pendiente o si venció sin respuesta. */
    @Column(name = "respondida_en")
    private LocalDateTime respondidaEn;

    public static Invitacion nueva(Taller taller, Productor productor, Usuario invitadaPor, LocalDateTime ahora) {
        Invitacion invitacion = new Invitacion();
        invitacion.taller = taller;
        invitacion.productor = productor;
        invitacion.invitadoPor = invitadaPor;
        invitacion.estado = EstadoInvitacion.PENDIENTE;
        invitacion.creadaEn = ahora;
        invitacion.expiraEn = ahora.plus(VIGENCIA);
        return invitacion;
    }

    // ---------- Consultas ----------

    /** Pendiente y todavía dentro del plazo: es la única que se puede responder. */
    public boolean estaVigente(LocalDateTime ahora) {
        return estado == EstadoInvitacion.PENDIENTE && ahora.isBefore(expiraEn);
    }

    /**
     * Pendiente pero con el plazo cumplido. En la base puede seguir figurando PENDIENTE hasta que alguien
     * la toque (no hay un proceso que las marque solo): por eso el vencimiento se decide con este método,
     * no mirando únicamente el estado.
     */
    public boolean vencioSinRespuesta(LocalDateTime ahora) {
        return estado == EstadoInvitacion.PENDIENTE && !ahora.isBefore(expiraEn);
    }

    /**
     * El estado tal como hay que mostrarlo: una PENDIENTE con el plazo cumplido se ve como VENCIDA,
     * aunque en la base todavía no se haya marcado.
     */
    public EstadoInvitacion estadoAl(LocalDateTime ahora) {
        return vencioSinRespuesta(ahora) ? EstadoInvitacion.VENCIDA : estado;
    }

    // ---------- Transiciones ----------

    /** El productor acepta. Quien llama tiene que crear o reactivar el vínculo en la misma transacción. */
    public void aceptar(LocalDateTime ahora) {
        exigirVigente(ahora, "aceptar");
        this.estado = EstadoInvitacion.ACEPTADA;
        this.respondidaEn = ahora;
    }

    /** El productor rechaza. No se crea vínculo; el taller lo puede volver a invitar con una invitación nueva. */
    public void rechazar(LocalDateTime ahora) {
        exigirVigente(ahora, "rechazar");
        this.estado = EstadoInvitacion.RECHAZADA;
        this.respondidaEn = ahora;
    }

    /** Deja asentado en la base que venció. Solo si estaba pendiente y el plazo ya pasó. */
    public void marcarVencida(LocalDateTime ahora) {
        if (!vencioSinRespuesta(ahora)) {
            throw new IllegalStateException("La invitación " + id + " no está vencida (estado " + estado + ")");
        }
        this.estado = EstadoInvitacion.VENCIDA;
    }

    private void exigirVigente(LocalDateTime ahora, String accion) {
        if (vencioSinRespuesta(ahora)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "La invitación venció: pedile al taller que te vuelva a invitar");
        }
        if (estado != EstadoInvitacion.PENDIENTE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede " + accion + " una invitación que ya está " + estado);
        }
    }
}
