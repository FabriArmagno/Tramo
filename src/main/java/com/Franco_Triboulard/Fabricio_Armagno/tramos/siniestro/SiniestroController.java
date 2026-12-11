package com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.security.UsuarioActual;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.dto.NuevoSiniestroRequest;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.dto.SiniestroResponse;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@RequestMapping
@AllArgsConstructor
public class SiniestroController {
    private final SiniestroService siniestroService;

    public ResponseEntity<SiniestroResponse> crearSiniestro(@AuthenticationPrincipal Jwt jwt,
                                         @RequestBody NuevoSiniestroRequest request) {
        Long tallerId = UsuarioActual.de(jwt).tallerIdRequerido();
        return ResponseEntity.of(siniestroService.crearSiniestro(tallerId,request));
    }
}
