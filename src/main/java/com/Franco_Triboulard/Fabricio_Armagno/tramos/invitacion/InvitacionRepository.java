package com.Franco_Triboulard.Fabricio_Armagno.tramos.invitacion;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.invitacion.enums.EstadoInvitacion;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface InvitacionRepository extends JpaRepository<Invitacion, Long> {

    /** Invitaciones del productor que todavía puede responder (pendientes y dentro del plazo), la más nueva primero. */
    @EntityGraph(attributePaths = "taller")
    List<Invitacion> findByProductorIdAndEstadoAndExpiraEnAfterOrderByCreadaEnDesc(
            Long productorId, EstadoInvitacion estado, LocalDateTime ahora);

    /** Una invitación del productor logueado. Si es de otro productor, no la encuentra. */
    @EntityGraph(attributePaths = "taller")
    Optional<Invitacion> findByIdAndProductorId(Long id, Long productorId);

    /** Todas las invitaciones que mandó un taller, la más nueva primero. Trae productor y usuario para mostrar el nombre. */
    @EntityGraph(attributePaths = {"productor", "productor.usuario"})
    List<Invitacion> findByTallerIdOrderByCreadaEnDesc(Long tallerId);

    /** La primera invitación sale junto con el alta: su taller es el que creó la cuenta del productor. */
    Optional<Invitacion> findFirstByProductorIdOrderByIdAsc(Long productorId);

    /** Pendientes (vigentes o ya vencidas sin marcar) de un taller a un productor. */
    List<Invitacion> findByTallerIdAndProductorIdAndEstado(Long tallerId, Long productorId, EstadoInvitacion estado);
}
