package com.Franco_Triboulard.Fabricio_Armagno.tramos.taller;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller.dto.NuevoTallerRequest;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller.dto.TallerResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/talleres")
@RequiredArgsConstructor
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class TallerController {

    private final TallerService tallerService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<TallerResponse> crear(@RequestBody @Valid NuevoTallerRequest request) {
        return ResponseEntity.ok(tallerService.crear(request));
    }

    @GetMapping
    public ResponseEntity<List<TallerResponse>> listar() {
        return ResponseEntity.ok(tallerService.listar());
    }
}
