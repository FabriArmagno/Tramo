package com.Franco_Triboulard.Fabricio_Armagno.tramos.productor;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.dto.NuevoProductorRequest;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.dto.ProductorResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.security.UsuarioActual;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/productores")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class ProductorController {

    private final ProductorService productorService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductorResponse crear(@AuthenticationPrincipal Jwt jwt,
                                   @RequestBody @Valid NuevoProductorRequest request) {
        return productorService.crear(UsuarioActual.de(jwt).tallerIdRequerido(), request);
    }

    @GetMapping
    public List<ProductorResponse> listar(@AuthenticationPrincipal Jwt jwt) {
        return productorService.listar(UsuarioActual.de(jwt).tallerIdRequerido());
    }
}
