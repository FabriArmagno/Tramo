package com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.security.UsuarioActual;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.dto.NuevoSiniestroRequest;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.dto.SiniestroResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/siniestros")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class SiniestroController {
    private final SiniestroService siniestroService;

    @PostMapping
    public ResponseEntity<SiniestroResponse> crearSiniestro(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody NuevoSiniestroRequest request)
    {
        Long tallerId = UsuarioActual.de(jwt).tallerIdRequerido();

        return ResponseEntity.ok(siniestroService.crearSiniestro(request, tallerId));
    }
}
