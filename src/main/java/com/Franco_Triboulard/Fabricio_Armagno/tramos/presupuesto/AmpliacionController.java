package com.Franco_Triboulard.Fabricio_Armagno.tramos.presupuesto;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.presupuesto.dto.ResponderAmpliacionRequest;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.presupuesto.dto.SolicitarAmpliacionRequest;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.security.UsuarioActual;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.dto.SiniestroDetalleResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ampliacion")
@PreAuthorize("hasAnyRole('ADMIN', 'EMPLEADO')")
@RequiredArgsConstructor
public class AmpliacionController {
    private final AmpliacionService ampliacionService;

    @PostMapping("/{siniestroId}")
    public ResponseEntity<SiniestroDetalleResponse> solicitar(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long siniestroId,
            @Valid @RequestBody SolicitarAmpliacionRequest request) {
        UsuarioActual yo = UsuarioActual.de(jwt);

        return ResponseEntity.ok(ampliacionService.solicitar(
                siniestroId, request, yo.tallerIdRequerido(), yo.usuarioId()));
    }

    /** ampliacionId es el id del presupuesto de tipo AMPLIACION. */
    @PatchMapping("/{ampliacionId}/respuesta")
    public ResponseEntity<SiniestroDetalleResponse> responder(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long ampliacionId,
            @Valid @RequestBody ResponderAmpliacionRequest request) {
        UsuarioActual yo = UsuarioActual.de(jwt);

        return ResponseEntity.ok(ampliacionService.responder(
                ampliacionId, request, yo.tallerIdRequerido(), yo.usuarioId()));
    }
}
