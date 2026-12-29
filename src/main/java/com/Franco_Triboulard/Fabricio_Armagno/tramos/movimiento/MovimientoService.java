package com.Franco_Triboulard.Fabricio_Armagno.tramos.movimiento;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.movimiento.dto.MovimientoRequest;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.Siniestro;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.SiniestroRepository;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.dto.SiniestroDetalleResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.enums.EstadoSiniestro;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.mapper.SiniestroMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class MovimientoService {
    private final MovimientoRepository movimientoRepository;
    private final SiniestroRepository siniestroRepository;
    private final SiniestroMapper siniestroMapper;

    public Movimiento nuevoMovimiento(Siniestro s, EstadoSiniestro estado, String observacion){
        Movimiento movimiento = new Movimiento();
        movimiento.setEstado(estado);
        movimiento.setObservacion(observacion);
        movimiento.setFechaHora(LocalDateTime.now());
        s.agregarMovimiento(movimiento);

        if(estado!=null){
            s.setEstadoActual(estado);
        }

        return movimiento;
    }

    @Transactional
    public SiniestroDetalleResponse registrarMovimiento(Long siniestroId, MovimientoRequest req, Long tallerId, Long usuarioId){
        Siniestro siniestro = siniestroRepository.findByIdAndTallerId(siniestroId, tallerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Siniestro no encontrado"));

        // estado null = solo agregar observación
        if(req.estado() != null){
            // TODO: validar que se pueda pasar de siniestro.getEstadoActual() a req.estado() (409 si no)

            switch (req.estado()) {
                case PENDIENTE_INSPECCION -> {
                    // TODO
                }
                case EN_INSPECCION -> {
                    // TODO
                }
                case ORDEN_SOLICITADA -> {
                    // TODO: crear presupuesto ORIGINAL en ENVIADO (montoPresupuestado, montoFranquicia)
                }
                case ORDEN_RECHAZADA -> {
                    // TODO: presupuesto a RECHAZADO (motivoRechazo)
                }
                case ESPERANDO_REPUESTOS -> {
                    // TODO: presupuesto a APROBADO; llegadaEstimada, proveedor, retiraVehiculo -> fueraDelTaller
                }
                case REPUESTOS_RECIBIDOS -> {
                    // TODO: si está fuera del taller, turno de REINGRESO
                }
                case EN_REPARACION -> {
                    // TODO: fueraDelTaller = false
                }
                case AMPLIACION_SOLICITADA -> {
                    // TODO: crear presupuesto AMPLIACION en ENVIADO (montoPresupuestado)
                }
                case LISTO_ENTREGA -> {
                    // TODO
                }
                case ENTREGADO -> {
                    // TODO
                }
            }
        }

        // TODO: registrar el movimiento con nuevoMovimiento(...) y guardar el autor (usuarioId)

        return siniestroMapper.toResponseDetalle(siniestro);
    }
}
