package com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.security.UsuarioActual;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.dto.NuevoSiniestroRequest;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.dto.SiniestroDetalleResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.dto.SiniestroProductorResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.dto.SiniestroResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/siniestros")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class SiniestroController {
    private final SiniestroService siniestroService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLEADO')")
    public ResponseEntity<SiniestroResponse> crearSiniestro(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody NuevoSiniestroRequest request)
    {
        Long tallerId = UsuarioActual.de(jwt).tallerIdRequerido();
        return ResponseEntity.ok(siniestroService.crearSiniestro(request, tallerId));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLEADO')")
    public ResponseEntity<List<SiniestroResponse>> getSiniestrosByTaller(@AuthenticationPrincipal Jwt jwt) {
        Long tallerId = UsuarioActual.de(jwt).tallerIdRequerido();

        return ResponseEntity.ok(siniestroService.getSiniestrosByTaller(tallerId));
    }

    @GetMapping("/productor")
    @PreAuthorize("hasRole('PRODUCTOR')")
    public ResponseEntity<List<SiniestroProductorResponse>>getSiniestrosByProductor(@AuthenticationPrincipal Jwt jwt){
        Long productorId = UsuarioActual.de(jwt).productorIdRequerido();

        return ResponseEntity.ok(siniestroService.getSiniestrosByProductor(productorId));
    }

    @GetMapping("/{id}/taller")
    public ResponseEntity<SiniestroDetalleResponse>getSiniestroByIdAndTaller(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id){
        Long tallerId = UsuarioActual.de(jwt).tallerIdRequerido();
        return ResponseEntity.ok(siniestroService.getSiniestroByIdAndTallerId(id,  tallerId));
    }

    @GetMapping("/{id}/productor")
    @PreAuthorize("hasRole('PRODUCTOR')")
    public ResponseEntity<SiniestroDetalleResponse>getSiniestroByIdAndProductor(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id){
        Long productorId = UsuarioActual.de(jwt).productorIdRequerido();
        return ResponseEntity.ok(siniestroService.getSiniestroByIdAndProductorId(id, productorId));
    }
}
