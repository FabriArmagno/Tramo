package com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.enums;

public enum EstadoSiniestro {
    PENDIENTE_INSPECCION,
    EN_INSPECCION,
    ORDEN_SOLICITADA,
    ORDEN_RECHAZADA,
    ESPERANDO_REPUESTOS,
    REPUESTOS_RECIBIDOS,
    EN_REPARACION,
    AMPLIACION_SOLICITADA,
    LISTO_ENTREGA,
    ENTREGADO;

    public static EstadoSiniestro inicial(boolean yaEnTaller){
        return yaEnTaller ? EN_INSPECCION : PENDIENTE_INSPECCION;
    }
}
