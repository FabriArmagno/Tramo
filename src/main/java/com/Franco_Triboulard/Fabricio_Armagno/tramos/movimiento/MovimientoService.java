package com.Franco_Triboulard.Fabricio_Armagno.tramos.movimiento;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.movimiento.dto.MovimientoRequest;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.presupuesto.Presupuesto;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.presupuesto.enums.EstadoPresupuesto;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.presupuesto.enums.TipoPresupuesto;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.Siniestro;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.SiniestroRepository;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.dto.SiniestroDetalleResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.enums.EstadoSiniestro;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.mapper.SiniestroMapper;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.turno.TurnoService;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.turno.enums.TipoTurno;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.usuario.UsuarioService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MovimientoService {
    private final MovimientoRepository movimientoRepository;
    private final SiniestroRepository siniestroRepository;
    private final SiniestroMapper siniestroMapper;
    private final TurnoService turnoService;
    private final UsuarioService usuarioService;

    public Movimiento nuevoMovimiento(Siniestro s, EstadoSiniestro estado, String observacion, Long usuarioId){
        Movimiento movimiento = new Movimiento();
        movimiento.setEstado(estado);
        movimiento.setObservacion(observacion);
        movimiento.setFechaHora(LocalDateTime.now());
        movimiento.setAutor(usuarioService.referencia(usuarioId));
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

        // Ya está esperando repuestos y mandan ese estado de nuevo: se retiró el auto, cambió la fecha o llegó una parte
        boolean actualizaRepuestos = req.estado() == EstadoSiniestro.ESPERANDO_REPUESTOS
                && siniestro.getEstadoActual() == EstadoSiniestro.ESPERANDO_REPUESTOS;

        // estado null = solo agregar observación
        if(actualizaRepuestos){
            actualizarRepuestos(siniestro, req);
        } else if(req.estado() != null){
            validarCambio(siniestro.getEstadoActual(), req.estado());

            switch (req.estado()) {
                case PENDIENTE_INSPECCION, ENTREGADO -> {
                    // Solo cambian el estado
                }
                case EN_INSPECCION -> siniestro.setFueraDelTaller(false);
                case ORDEN_SOLICITADA -> solicitarOrden(siniestro, req);
                case ORDEN_RECHAZADA -> rechazarOrden(siniestro, req.motivoRechazo());
                case ESPERANDO_REPUESTOS -> {
                    aprobarOriginal(siniestro);
                    siniestro.setLlegadaEstimadaRepuestos(req.llegadaEstimada());
                    siniestro.setProveedorRepuestos(req.proveedor());
                    if(req.retiraVehiculo() != null){
                        siniestro.setFueraDelTaller(req.retiraVehiculo());
                    }
                    crearTurnoSiHayFecha(siniestro, TipoTurno.REINGRESO, req);
                }
                case REPUESTOS_RECIBIDOS -> crearTurnoSiHayFecha(siniestro, TipoTurno.REINGRESO, req);
                case EN_REPARACION -> {
                    aprobarOriginal(siniestro);
                    siniestro.setFueraDelTaller(false);
                }
                case LISTO_ENTREGA -> {
                    siniestro.setFueraDelTaller(false);
                    crearTurnoSiHayFecha(siniestro, TipoTurno.ENTREGA_VEHICULO, req);
                }
            }
        }

        // Una actualización no lleva estado: así la fecha en que empezó a esperar repuestos no cambia
        Movimiento movimiento = nuevoMovimiento(siniestro, actualizaRepuestos ? null : req.estado(), req.observacion(), usuarioId);
        movimiento.setRepuestosFaltantes(trimONull(req.repuestosFaltantes()));

        // Inserta ahora para que la respuesta salga con los ids nuevos
        siniestroRepository.flush();

        return siniestroMapper.toResponseDetalle(siniestro);
    }

    /** Se puede pasar a cualquier estado; solo se frena lo que no tiene sentido. */
    private void validarCambio(EstadoSiniestro actual, EstadoSiniestro nuevo){
        if(actual == EstadoSiniestro.ENTREGADO){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El vehículo ya fue entregado");
        }
        if(actual == nuevo){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El siniestro ya está en ese estado");
        }
    }

    /** Cambia solo los datos que vienen; el resto queda como estaba. */
    private void actualizarRepuestos(Siniestro s, MovimientoRequest req){
        if(trimONull(req.observacion()) == null && trimONull(req.repuestosFaltantes()) == null){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Contá en la observación qué cambió");
        }
        if(req.llegadaEstimada() != null) s.setLlegadaEstimadaRepuestos(req.llegadaEstimada());
        if(trimONull(req.proveedor()) != null) s.setProveedorRepuestos(req.proveedor().trim());
        if(req.retiraVehiculo() != null) s.setFueraDelTaller(req.retiraVehiculo());
        crearTurnoSiHayFecha(s, TipoTurno.REINGRESO, req);
    }

    /** Si el último presupuesto original no fue rechazado (se volvió atrás), se reabre en vez de duplicarlo. */
    private void solicitarOrden(Siniestro s, MovimientoRequest req){
        Presupuesto ultimo = s.getPresupuestos().stream()
                .filter(p -> p.getTipoPresupuesto() == TipoPresupuesto.ORIGINAL)
                .max(Comparator.comparing(Presupuesto::getId))
                .orElse(null);

        if(ultimo == null || ultimo.getEstadoPresupuesto() == EstadoPresupuesto.RECHAZADO){
            if(req.montoPresupuestado() == null){
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El monto presupuestado es obligatorio");
            }
            s.agregarPresupuesto(Presupuesto.enviado(TipoPresupuesto.ORIGINAL, req.montoPresupuestado(), req.montoFranquicia(), req.enviadoEn()));
            return;
        }

        ultimo.setEstadoPresupuesto(EstadoPresupuesto.ENVIADO);
        ultimo.setRespondidoEn(null);
        if(req.montoPresupuestado() != null) ultimo.setMontoPresupuestado(req.montoPresupuestado());
        if(req.montoFranquicia() != null) ultimo.setMontoFranquicia(req.montoFranquicia());
        if(req.enviadoEn() != null) ultimo.setEnviadoEn(req.enviadoEn());
    }

    private void rechazarOrden(Siniestro s, String motivo){
        if(motivo == null || motivo.isBlank()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El motivo de rechazo es obligatorio");
        }
        originalPendiente(s)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "No hay un presupuesto enviado para rechazar"))
                .rechazar(motivo);
    }

    /** No falla si no hay ninguno: el taller puede haberse salteado ese paso. */
    private void aprobarOriginal(Siniestro s){
        originalPendiente(s).ifPresent(Presupuesto::aprobar);
    }

    /** Las ampliaciones no entran acá: se responden aparte (ver AmpliacionService). */
    private Optional<Presupuesto> originalPendiente(Siniestro s){
        return s.getPresupuestos().stream()
                .filter(p -> p.getTipoPresupuesto() == TipoPresupuesto.ORIGINAL)
                .filter(p -> p.getEstadoPresupuesto() == EstadoPresupuesto.ENVIADO)
                .findFirst();
    }

    private void crearTurnoSiHayFecha(Siniestro s, TipoTurno tipo, MovimientoRequest req){
        if(req.fechaTurno() != null){
            turnoService.crearTurno(tipo, req.fechaTurno(), req.horaTurno(), s);
        }
    }

    private static String trimONull(String valor){
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
