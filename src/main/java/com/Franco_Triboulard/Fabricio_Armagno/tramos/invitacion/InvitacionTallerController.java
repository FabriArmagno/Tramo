package com.Franco_Triboulard.Fabricio_Armagno.tramos.invitacion;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.invitacion.dto.InvitacionEnviadaResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.invitacion.dto.InvitarProductorRequest;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.security.UsuarioActual;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/taller/invitaciones")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class InvitacionTallerController {

    private final InvitacionService invitacionService;

    /** Invita a un productor existente. 409 si ya está vinculado o tiene una invitación pendiente vigente. */
    @PostMapping
    public ResponseEntity<InvitacionEnviadaResponse> invitar(@AuthenticationPrincipal Jwt jwt,
                                                             @RequestBody @Valid InvitarProductorRequest request) {
        UsuarioActual admin = UsuarioActual.de(jwt);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(invitacionService.invitarExistente(admin.tallerIdRequerido(), request.productorId(), admin.usuarioId()));
    }

    /** Reenvía el aviso al productor (con link nuevo si no activó su cuenta). 409 si la invitación ya no está vigente. */
    @PostMapping("/{invitacionId}/reenviar")
    public ResponseEntity<Void> reenviar(@AuthenticationPrincipal Jwt jwt, @PathVariable Long invitacionId) {
        invitacionService.reenviar(invitacionId, UsuarioActual.de(jwt).tallerIdRequerido());
        return ResponseEntity.noContent().build();
    }

    /** Todas las invitaciones que mandó el taller: pendientes, aceptadas, rechazadas y vencidas. */
    @GetMapping
    public ResponseEntity<List<InvitacionEnviadaResponse>> enviadas(@AuthenticationPrincipal Jwt jwt) {
        Long tallerId = UsuarioActual.de(jwt).tallerIdRequerido();
        return ResponseEntity.ok(invitacionService.enviadasPorTaller(tallerId));
    }
}
