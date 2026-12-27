package com.Franco_Triboulard.Fabricio_Armagno.tramos.invitacion;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.security.UsuarioActual;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller_productor.dto.InvitacionResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/productor/invitaciones")
@PreAuthorize("hasRole('PRODUCTOR')")
@RequiredArgsConstructor
public class InvitacionProductorController {

    private final InvitacionService invitacionService;

    /** Invitaciones pendientes y vigentes del productor logueado. */
    @GetMapping
    public ResponseEntity<List<InvitacionResponse>> pendientes(@AuthenticationPrincipal Jwt jwt) {
        Long productorId = UsuarioActual.de(jwt).productorIdRequerido();
        return ResponseEntity.ok(invitacionService.pendientesDelProductor(productorId));
    }

    @PostMapping("/{invitacionId}/aceptar")
    public ResponseEntity<InvitacionResponse> aceptar(@AuthenticationPrincipal Jwt jwt,
                                                      @PathVariable Long invitacionId) {
        Long productorId = UsuarioActual.de(jwt).productorIdRequerido();
        return ResponseEntity.ok(invitacionService.aceptar(invitacionId, productorId));
    }

    @PostMapping("/{invitacionId}/rechazar")
    public ResponseEntity<InvitacionResponse> rechazar(@AuthenticationPrincipal Jwt jwt,
                                                       @PathVariable Long invitacionId) {
        Long productorId = UsuarioActual.de(jwt).productorIdRequerido();
        return ResponseEntity.ok(invitacionService.rechazar(invitacionId, productorId));
    }
}
