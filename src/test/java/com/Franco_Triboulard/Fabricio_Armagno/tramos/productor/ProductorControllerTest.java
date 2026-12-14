package com.Franco_Triboulard.Fabricio_Armagno.tramos.productor;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.security.SecurityConfig;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.security.UsuarioDetailsService;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller_productor.TallerProductorService;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller_productor.dto.InvitacionResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller_productor.enums.EstadoVinculo;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.usuario.Rol;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Permisos de los endpoints de invitaciones: solo el PRODUCTOR, y siempre con el productorId de su JWT. */
@WebMvcTest(ProductorController.class)
@Import(SecurityConfig.class)
@TestPropertySource(properties = "tramos.security.jwt-secret=secreto-de-test-con-al-menos-32-caracteres!!")
class ProductorControllerTest {

    private static final Long JUAN = 7L;

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private ProductorService productorService;

    @MockitoBean
    private TallerProductorService tallerProductorService;

    @MockitoBean
    private UsuarioDetailsService usuarioDetailsService;

    private static RequestPostProcessor productor(Long productorId) {
        return jwt()
                .jwt(j -> {
                    j.claim("usuarioId", 100L).claim("rol", Rol.PRODUCTOR.name());
                    if (productorId != null) {
                        j.claim("productorId", productorId);
                    }
                })
                .authorities(new SimpleGrantedAuthority("ROLE_PRODUCTOR"));
    }

    private static RequestPostProcessor delTaller(Rol rol) {
        return jwt()
                .jwt(j -> j.claim("usuarioId", 200L).claim("rol", rol.name()).claim("tallerId", 1L))
                .authorities(new SimpleGrantedAuthority("ROLE_" + rol.name()));
    }

    private static InvitacionResponse invitacion(EstadoVinculo estado) {
        return new InvitacionResponse(1L, "Taller A", estado, LocalDateTime.now(), null, null);
    }

    // ---------- El productor usa SU productorId (del JWT) ----------

    @Test
    void elProductorVeSusInvitacionesPendientes() throws Exception {
        when(tallerProductorService.invitacionesPendientes(JUAN)).thenReturn(List.of(invitacion(EstadoVinculo.INVITADO)));

        mvc.perform(get("/productor/invitaciones").with(productor(JUAN)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].tallerNombre").value("Taller A"));

        verify(tallerProductorService).invitacionesPendientes(JUAN);
    }

    @Test
    void elProductorAceptaConElProductorIdDeSuJwt() throws Exception {
        when(tallerProductorService.aceptarInvitacion(1L, JUAN)).thenReturn(invitacion(EstadoVinculo.ACTIVO));

        mvc.perform(post("/productor/invitaciones/1/aceptar").with(productor(JUAN)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estadoVinculo").value("ACTIVO"));

        verify(tallerProductorService).aceptarInvitacion(1L, JUAN);
    }

    @Test
    void elProductorRechazaConElProductorIdDeSuJwt() throws Exception {
        when(tallerProductorService.rechazarInvitacion(1L, JUAN)).thenReturn(invitacion(EstadoVinculo.RECHAZADO));

        mvc.perform(post("/productor/invitaciones/1/rechazar").with(productor(JUAN)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estadoVinculo").value("RECHAZADO"));

        verify(tallerProductorService).rechazarInvitacion(1L, JUAN);
    }

    @Test
    void aceptarDosVecesDevuelve409() throws Exception {
        when(tallerProductorService.aceptarInvitacion(1L, JUAN))
                .thenThrow(new ResponseStatusException(HttpStatus.CONFLICT, "No hay una invitación pendiente"));

        mvc.perform(post("/productor/invitaciones/1/aceptar").with(productor(JUAN)))
                .andExpect(status().isConflict());
    }

    @Test
    void conRolProductorPeroSinProductorIdEnElJwtDevuelve403() throws Exception {
        mvc.perform(post("/productor/invitaciones/1/aceptar").with(productor(null)))
                .andExpect(status().isForbidden());

        verifyNoInteractions(tallerProductorService);
    }

    // ---------- Otros roles no pueden responder invitaciones ----------

    @Test
    void unAdminNoPuedeAceptarInvitaciones() throws Exception {
        mvc.perform(post("/productor/invitaciones/1/aceptar").with(delTaller(Rol.ADMIN)))
                .andExpect(status().isForbidden());

        verify(tallerProductorService, never()).aceptarInvitacion(anyLong(), anyLong());
    }

    @Test
    void unEmpleadoNoPuedeRechazarInvitaciones() throws Exception {
        mvc.perform(post("/productor/invitaciones/1/rechazar").with(delTaller(Rol.EMPLEADO)))
                .andExpect(status().isForbidden());

        verify(tallerProductorService, never()).rechazarInvitacion(anyLong(), anyLong());
    }

    @Test
    void unAdminNoVeInvitacionesDeProductores() throws Exception {
        mvc.perform(get("/productor/invitaciones").with(delTaller(Rol.ADMIN)))
                .andExpect(status().isForbidden());
    }

    @Test
    void sinTokenDevuelve401() throws Exception {
        mvc.perform(get("/productor/invitaciones"))
                .andExpect(status().isUnauthorized());
    }

    // ---------- El productor no puede usar el endpoint del ADMIN ----------

    @Test
    void unProductorNoPuedeCrearProductores() throws Exception {
        mvc.perform(post("/productor/crear").with(productor(JUAN))
                        .contentType("application/json")
                        .content("""
                                {"usuario": {"nombre": "Ana", "apellido": "Gómez", "email": "ana@test.com", "password": "12345678"},
                                 "nroMatricula": "999"}
                                """))
                .andExpect(status().isForbidden());

        verifyNoInteractions(productorService);
    }
}
