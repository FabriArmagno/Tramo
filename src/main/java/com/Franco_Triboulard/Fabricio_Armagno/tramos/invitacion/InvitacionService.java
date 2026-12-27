package com.Franco_Triboulard.Fabricio_Armagno.tramos.invitacion;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.activacion.ActivacionService;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.invitacion.dto.InvitacionEnviadaResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.Productor;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.ProductorRepository;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller.TallerService;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller_productor.TallerProductorService;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller_productor.dto.InvitacionResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.invitacion.enums.EstadoInvitacion;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.usuario.Usuario;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.usuario.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Invitaciones de un taller a un productor.
 * El taller invita; el productor solo acepta o rechaza. Aceptar crea (o reactiva) el vínculo.
 */
@Service
@RequiredArgsConstructor
public class InvitacionService {
    private final InvitacionRepository invitacionRepository;
    private final TallerProductorService tallerProductorService;
    private final TallerService tallerService;
    private final UsuarioRepository usuarioRepository;
    private final ProductorRepository productorRepository;
    private final ActivacionService activacionService;
    private final ApplicationEventPublisher eventPublisher;

    // ---------- Lado del ADMINTALLER ----------

    @Transactional
    public InvitacionEnviadaResponse invitarExistente(Long tallerId, Long productorId, Long adminUsuarioId) {
        Productor productor = productorRepository.findById(productorId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe ese productor"));
        Invitacion invitacion = invitar(tallerId, productor, adminUsuarioId);
        return InvitacionEnviadaResponse.de(invitacion, LocalDateTime.now());
    }

    /** Todas las invitaciones que mandó el taller del ADMIN (cualquier estado), la más nueva primero. */
    @Transactional(readOnly = true)
    public List<InvitacionEnviadaResponse> enviadasPorTaller(Long tallerId) {
        LocalDateTime ahora = LocalDateTime.now();
        return invitacionRepository.findByTallerIdOrderByCreadaEnDesc(tallerId)
                .stream()
                .map(invitacion -> InvitacionEnviadaResponse.de(invitacion, ahora))
                .toList();
    }


    @Transactional
    public Invitacion invitar(Long tallerId, Productor productor, Long invitadaPorUsuarioId) {
        LocalDateTime ahora = LocalDateTime.now();

        if (tallerProductorService.estaActivo(tallerId, productor.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El productor ya está vinculado a tu taller");
        }

        List<Invitacion> pendientes = invitacionRepository
                .findByTallerIdAndProductorIdAndEstado(tallerId, productor.getId(), EstadoInvitacion.PENDIENTE);
        for (Invitacion pendiente : pendientes) {
            if (pendiente.estaVigente(ahora)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "El productor ya tiene una invitación pendiente de tu taller (vence el " + pendiente.getExpiraEn().toLocalDate() + ")");
            }
            pendiente.marcarVencida(ahora);
        }

        Invitacion invitacion = Invitacion.nueva(
                tallerService.referencia(tallerId),
                productor,
                usuarioRepository.getReferenceById(invitadaPorUsuarioId),
                ahora);
        invitacionRepository.save(invitacion);
        avisar(invitacion);
        return invitacion;
    }

    /** Vuelve a avisarle al productor, por si el mail se perdió. No extiende el plazo de la invitación. */
    @Transactional
    public void reenviar(Long invitacionId, Long tallerId) {
        Invitacion invitacion = invitacionRepository.findById(invitacionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe esa invitación"));
        if (!invitacion.getTaller().getId().equals(tallerId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Esa invitación es de otro taller");
        }
        if (!invitacion.estaVigente(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "La invitación ya no está pendiente: si querés, invitalo de nuevo");
        }
        avisar(invitacion);
    }

    /** Avisa de nuevo si el taller tiene una invitación vigente a ese productor; si no, no hace nada. */
    @Transactional
    public void reenviarSiHayVigente(Long tallerId, Long productorId) {
        LocalDateTime ahora = LocalDateTime.now();
        invitacionRepository.findByTallerIdAndProductorIdAndEstado(tallerId, productorId, EstadoInvitacion.PENDIENTE)
                .stream()
                .filter(invitacion -> invitacion.estaVigente(ahora))
                .forEach(this::avisar);
    }

    @Transactional(readOnly = true)
    public boolean creoLaCuenta(Long tallerId, Long productorId) {
        return invitacionRepository.findFirstByProductorIdOrderByIdAsc(productorId)
                .map(primera -> primera.getTaller().getId().equals(tallerId))
                .orElse(false);
    }

    private void avisar(Invitacion invitacion) {
        Usuario usuario = invitacion.getProductor().getUsuario();
        String token = usuario.isPendienteDeActivacion() ? activacionService.generarToken(usuario) : null;
        eventPublisher.publishEvent(new AvisoInvitacionEvent(
                usuario.getEmail(), usuario.getNombre(), invitacion.getTaller().getNombre(), token));
    }

    // ---------- Lado del PRODUCTOR ----------

    /** Invitaciones que el productor todavía puede responder, la más nueva primero. Las vencidas no aparecen. */
    @Transactional(readOnly = true)
    public List<InvitacionResponse> pendientesDelProductor(Long productorId) {
        return invitacionRepository
                .findByProductorIdAndEstadoAndExpiraEnAfterOrderByCreadaEnDesc(
                        productorId, EstadoInvitacion.PENDIENTE, LocalDateTime.now())
                .stream()
                .map(InvitacionResponse::de)
                .toList();
    }

    @Transactional
    public InvitacionResponse aceptar(Long invitacionId, Long productorId) {
        LocalDateTime ahora = LocalDateTime.now();
        Invitacion invitacion = buscarDelProductor(invitacionId, productorId);
        invitacion.aceptar(ahora);
        tallerProductorService.activarVinculo(invitacion.getTaller(), invitacion.getProductor(), ahora);
        return InvitacionResponse.de(invitacionRepository.save(invitacion));
    }

    @Transactional
    public InvitacionResponse rechazar(Long invitacionId, Long productorId) {
        Invitacion invitacion = buscarDelProductor(invitacionId, productorId);
        invitacion.rechazar(LocalDateTime.now());
        return InvitacionResponse.de(invitacionRepository.save(invitacion));
    }

    private Invitacion buscarDelProductor(Long invitacionId, Long productorId) {
        return invitacionRepository.findByIdAndProductorId(invitacionId, productorId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No tenés esa invitación"));
    }
}
