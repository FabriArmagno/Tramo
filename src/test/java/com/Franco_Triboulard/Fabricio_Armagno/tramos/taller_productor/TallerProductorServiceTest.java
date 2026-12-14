package com.Franco_Triboulard.Fabricio_Armagno.tramos.taller_productor;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.ProductorRepository;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller.Taller;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller.TallerService;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller_productor.dto.InvitacionResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller_productor.enums.EstadoVinculo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/**
 * Aislamiento entre productores: la invitación se busca SIEMPRE por (tallerId, productorId del JWT),
 * así que un productor no puede responder la invitación de otro.
 */
class TallerProductorServiceTest {

    private static final Long TALLER_ID = 1L;
    private static final Long JUAN = 7L;
    private static final Long OTRO_PRODUCTOR = 8L;

    private TallerProductorRepository repository;
    private TallerProductorService service;
    private TallerProductor invitacionDeJuan;

    @BeforeEach
    void setUp() {
        repository = mock(TallerProductorRepository.class);
        service = new TallerProductorService(repository, mock(ProductorRepository.class), mock(TallerService.class));

        Taller taller = new Taller();
        taller.setId(TALLER_ID);
        taller.setNombre("Taller A");

        invitacionDeJuan = new TallerProductor();
        invitacionDeJuan.setTaller(taller);
        invitacionDeJuan.setEstadoVinculo(EstadoVinculo.INVITADO);
        invitacionDeJuan.setInvitadoEn(LocalDateTime.now());

        when(repository.findByTallerIdAndProductorId(anyLong(), anyLong())).thenReturn(Optional.empty());
        when(repository.findByTallerIdAndProductorId(TALLER_ID, JUAN)).thenReturn(Optional.of(invitacionDeJuan));
        when(repository.save(any(TallerProductor.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void elProductorAceptaSuInvitacion() {
        InvitacionResponse respuesta = service.aceptarInvitacion(TALLER_ID, JUAN);

        assertThat(respuesta.estadoVinculo()).isEqualTo(EstadoVinculo.ACTIVO);
        assertThat(respuesta.tallerNombre()).isEqualTo("Taller A");
        verify(repository).save(invitacionDeJuan);
    }

    @Test
    void elProductorRechazaSuInvitacion() {
        InvitacionResponse respuesta = service.rechazarInvitacion(TALLER_ID, JUAN);

        assertThat(respuesta.estadoVinculo()).isEqualTo(EstadoVinculo.RECHAZADO);
        verify(repository).save(invitacionDeJuan);
    }

    @Test
    void otroProductorNoPuedeAceptarLaInvitacionDeJuan() {
        assertThatThrownBy(() -> service.aceptarInvitacion(TALLER_ID, OTRO_PRODUCTOR))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(e -> ((ResponseStatusException) e).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);

        assertThat(invitacionDeJuan.getEstadoVinculo()).isEqualTo(EstadoVinculo.INVITADO);
        verify(repository, never()).save(any());
    }

    @Test
    void otroProductorNoPuedeRechazarLaInvitacionDeJuan() {
        assertThatThrownBy(() -> service.rechazarInvitacion(TALLER_ID, OTRO_PRODUCTOR))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(e -> ((ResponseStatusException) e).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);

        assertThat(invitacionDeJuan.getEstadoVinculo()).isEqualTo(EstadoVinculo.INVITADO);
        verify(repository, never()).save(any());
    }

    @Test
    void sinInvitacionDeEseTallerDevuelve404() {
        assertThatThrownBy(() -> service.aceptarInvitacion(99L, JUAN))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(e -> ((ResponseStatusException) e).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }
}
