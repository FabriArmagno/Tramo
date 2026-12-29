package com.Franco_Triboulard.Fabricio_Armagno.tramos.movimiento.dto;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.enums.EstadoSiniestro;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Nuevo movimiento de un siniestro: un cambio de estado o solo una observación (estado = null).
 * No lleva tallerId ni usuario (salen del JWT) ni fecha (la pone el servidor).
 * Los datos de cada paso quedan null cuando no corresponden; el servicio valida los obligatorios.
 */
public record MovimientoRequest(
        EstadoSiniestro estado,

        @Size(max = 1000, message = "La observación no puede superar los 1000 caracteres")
        String observacion,

        // ORDEN_SOLICITADA
        @PositiveOrZero(message = "El monto presupuestado no puede ser negativo")
        @Digits(integer = 12, fraction = 2, message = "El monto presupuestado no es válido")
        BigDecimal montoPresupuestado,

        @PositiveOrZero(message = "La franquicia no puede ser negativa")
        @Digits(integer = 12, fraction = 2, message = "La franquicia no es válida")
        BigDecimal montoFranquicia,

        // Cuándo se mandó a la compañía; null = hoy
        @PastOrPresent(message = "La fecha de envío no puede ser futura")
        LocalDate enviadoEn,

        // ORDEN_RECHAZADA
        @Size(max = 300, message = "El motivo de rechazo no puede superar los 300 caracteres")
        String motivoRechazo,

        // ESPERANDO_REPUESTOS. Se puede mandar de nuevo estando en ese estado para actualizar solo lo que venga
        LocalDate llegadaEstimada,

        @Size(max = 120, message = "El proveedor no puede superar los 120 caracteres")
        String proveedor,

        Boolean retiraVehiculo,

        // Llegada parcial: qué falta
        @Size(max = 300, message = "Los repuestos faltantes no pueden superar los 300 caracteres")
        String repuestosFaltantes,

        // ESPERANDO_REPUESTOS y REPUESTOS_RECIBIDOS (turno de reingreso) / LISTO_ENTREGA (turno de entrega). Opcional
        @FutureOrPresent(message = "La fecha del turno no puede ser pasada")
        LocalDate fechaTurno,

        LocalTime horaTurno
) {
        @AssertTrue(message = "Indicá un estado o una observación")
        public boolean isMovimientoValido() {
                return estado != null || (observacion != null && !observacion.isBlank());
        }

        @AssertTrue(message = "Si faltan repuestos, el siniestro sigue en ESPERANDO_REPUESTOS")
        public boolean isFaltantesValido() {
                return repuestosFaltantes == null || repuestosFaltantes.isBlank() || estado == EstadoSiniestro.ESPERANDO_REPUESTOS;
        }

        @AssertTrue(message = "Indicá la fecha del turno")
        public boolean isTurnoValido() {
                return horaTurno == null || fechaTurno != null;
        }
}
