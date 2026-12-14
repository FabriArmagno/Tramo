package com.Franco_Triboulard.Fabricio_Armagno.tramos.taller_productor.invitaciones;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/productor/invitaciones")
@PreAuthorize("hasRole('PRODUCTOR')")

public class InvitacionController {

}
