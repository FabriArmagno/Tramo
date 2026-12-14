package com.Franco_Triboulard.Fabricio_Armagno.tramos.productor;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.dto.NuevoProductorRequest;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.dto.ProductorInvitadoResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.security.UsuarioActual;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller_productor.TallerProductorService;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller_productor.dto.InvitacionResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Endpoints de productores para dos roles distintos.
 * OJO: no hay @PreAuthorize en la clase; cada método nuevo tiene que llevar el suyo.
 */
@RestController
@RequestMapping("/productor")
@RequiredArgsConstructor
public class ProductorController {

    private final ProductorService productorService;
    private final TallerProductorService tallerProductorService;

    // ---------- ADMIN ----------

    /** Crea (o reutiliza por matrícula) el productor y lo invita al taller del ADMIN logueado. */
    @PostMapping("/crear")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductorInvitadoResponse> crear(@AuthenticationPrincipal Jwt jwt,
                                                           @RequestBody @Valid NuevoProductorRequest request) {
        Long tallerId = UsuarioActual.de(jwt).tallerIdRequerido();
        return ResponseEntity.status(HttpStatus.CREATED).body(productorService.crearProductor(request, tallerId));
    }

    // ---------- PRODUCTOR ----------
    // El productorId sale siempre del JWT; el tallerId del path solo elige cuál de sus invitaciones responde.

    /** Invitaciones pendientes del productor logueado. */
    @GetMapping("/invitaciones")
    @PreAuthorize("hasRole('PRODUCTOR')")
    public ResponseEntity<List<InvitacionResponse>> invitacionesPendientes(@AuthenticationPrincipal Jwt jwt) {
        Long productorId = UsuarioActual.de(jwt).productorIdRequerido();
        return ResponseEntity.ok(tallerProductorService.invitacionesPendientes(productorId));
    }

    @PostMapping("/invitaciones/{tallerId}/aceptar")
    @PreAuthorize("hasRole('PRODUCTOR')")
    public ResponseEntity<InvitacionResponse> aceptarInvitacion(@AuthenticationPrincipal Jwt jwt,
                                                                @PathVariable Long tallerId) {
        Long productorId = UsuarioActual.de(jwt).productorIdRequerido();
        return ResponseEntity.ok(tallerProductorService.aceptarInvitacion(tallerId, productorId));
    }

    @PostMapping("/invitaciones/{tallerId}/rechazar")
    @PreAuthorize("hasRole('PRODUCTOR')")
    public ResponseEntity<InvitacionResponse> rechazarInvitacion(@AuthenticationPrincipal Jwt jwt,
                                                                 @PathVariable Long tallerId) {
        Long productorId = UsuarioActual.de(jwt).productorIdRequerido();
        return ResponseEntity.ok(tallerProductorService.rechazarInvitacion(tallerId, productorId));
    }
}
