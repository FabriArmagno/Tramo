package com.Franco_Triboulard.Fabricio_Armagno.tramos.taller_productor;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller_productor.enums.EstadoVinculo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Reglas de estado del vínculo: solo una invitación pendiente (INVITADO) se puede aceptar o rechazar. */
class TallerProductorTest {

    private static TallerProductor vinculoEn(EstadoVinculo estado) {
        TallerProductor vinculo = new TallerProductor();
        vinculo.setEstadoVinculo(estado);
        vinculo.setInvitadoEn(LocalDateTime.now());
        return vinculo;
    }

    @Test
    void aceptarUnaInvitacionPendienteLaDejaActiva() {
        TallerProductor vinculo = vinculoEn(EstadoVinculo.INVITADO);

        vinculo.aceptar();

        assertThat(vinculo.getEstadoVinculo()).isEqualTo(EstadoVinculo.ACTIVO);
        assertThat(vinculo.getActivadoEn()).isNotNull();
        assertThat(vinculo.getRechazadoEn()).isNull();
    }

    @Test
    void rechazarUnaInvitacionPendienteLaDejaRechazada() {
        TallerProductor vinculo = vinculoEn(EstadoVinculo.INVITADO);

        vinculo.rechazar();

        assertThat(vinculo.getEstadoVinculo()).isEqualTo(EstadoVinculo.RECHAZADO);
        assertThat(vinculo.getRechazadoEn()).isNotNull();
        assertThat(vinculo.getActivadoEn()).isNull();
    }

    @ParameterizedTest
    @EnumSource(value = EstadoVinculo.class, names = "INVITADO", mode = EnumSource.Mode.EXCLUDE)
    void noSePuedeAceptarSiNoHayInvitacionPendiente(EstadoVinculo estado) {
        TallerProductor vinculo = vinculoEn(estado);

        assertThatThrownBy(vinculo::aceptar)
                .isInstanceOf(ResponseStatusException.class)
                .extracting(e -> ((ResponseStatusException) e).getStatusCode())
                .isEqualTo(HttpStatus.CONFLICT);
        assertThat(vinculo.getEstadoVinculo()).isEqualTo(estado);
    }

    @ParameterizedTest
    @EnumSource(value = EstadoVinculo.class, names = "INVITADO", mode = EnumSource.Mode.EXCLUDE)
    void noSePuedeRechazarSiNoHayInvitacionPendiente(EstadoVinculo estado) {
        TallerProductor vinculo = vinculoEn(estado);

        assertThatThrownBy(vinculo::rechazar)
                .isInstanceOf(ResponseStatusException.class)
                .extracting(e -> ((ResponseStatusException) e).getStatusCode())
                .isEqualTo(HttpStatus.CONFLICT);
        assertThat(vinculo.getEstadoVinculo()).isEqualTo(estado);
    }
}
