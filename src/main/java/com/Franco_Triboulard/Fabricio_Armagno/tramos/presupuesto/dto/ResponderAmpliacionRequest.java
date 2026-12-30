package com.Franco_Triboulard.Fabricio_Armagno.tramos.presupuesto.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Lo que contestó la compañía. */
public record ResponderAmpliacionRequest(
        @NotNull(message = "Indicá si la ampliación fue aprobada")
        Boolean aprobada,

        // Solo obligatorio si aprobada = false
        @Size(max = 300, message = "El motivo de rechazo no puede superar los 300 caracteres")
        String motivoRechazo
) {
        @AssertTrue(message = "El motivo de rechazo es obligatorio")
        public boolean isMotivoValido() {
                return !Boolean.FALSE.equals(aprobada) || (motivoRechazo != null && !motivoRechazo.isBlank());
        }
}
