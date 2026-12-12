package com.Franco_Triboulard.Fabricio_Armagno.tramos.productor;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.dto.NuevoProductorRequest;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.dto.ProductorInvitadoResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.security.UsuarioActual;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/productores")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class ProductorController {

    private final ProductorService productorService;

    /** Crea (o reutiliza por matrícula) el productor y lo invita al taller del ADMIN logueado. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductorInvitadoResponse crear(@AuthenticationPrincipal Jwt jwt,
                                           @RequestBody @Valid NuevoProductorRequest request) {
        Long tallerId = UsuarioActual.de(jwt).tallerIdRequerido();
        return productorService.crearProductor(request, tallerId);
    }
}
