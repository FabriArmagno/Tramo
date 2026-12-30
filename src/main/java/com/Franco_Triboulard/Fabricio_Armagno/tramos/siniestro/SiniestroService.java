package com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.compania.Compania;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.compania.CompaniaService;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.movimiento.MovimientoService;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.Productor;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.dto.*;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.enums.EstadoSiniestro;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.mapper.SiniestroMapper;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller.Taller;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller.TallerService;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller_productor.TallerProductorService;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.turno.TurnoService;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.turno.enums.TipoTurno;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.vehiculo.Vehiculo;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.vehiculo.VehiculoService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class SiniestroService {

    private final SiniestroRepository siniestroRepository;
    private final CompaniaService companiaService;
    private final TallerProductorService tallerProductorService;
    private final TallerService tallerService;
    private final VehiculoService vehiculoService;
    private final MovimientoService movimientoService;
    private final TurnoService  turnoService;
    private final SiniestroMapper siniestroMapper;

    @Transactional
    public SiniestroResponse crearSiniestro(NuevoSiniestroRequest req, Long tallerId, Long usuarioId) {
        Taller taller = tallerService.referencia(tallerId);
        Compania compania = companiaService.obtener(req.companiaId());

        validarNoDuplicado(tallerId, req.companiaId(), req.numeroSiniestro());

        Productor productor = tallerProductorService.obtenerProductorActivo(tallerId, req.productorId());
        Vehiculo vehiculo = vehiculoService.obtenerOCrear(taller, req.marca(), req.modelo(), req.patente(), req.anio());

        Siniestro s = siniestroMapper.toEntity(req, vehiculo, productor);
        s.setTaller(taller);
        s.setCompania(compania);
        s.setYaEnTaller(req.yaEnTaller());

        movimientoService.nuevoMovimiento(s, EstadoSiniestro.inicial(req.yaEnTaller()), req.observacion(), usuarioId);

        if(!req.yaEnTaller()){
            turnoService.crearTurno(TipoTurno.INGRESO, req.fechaIngreso(), req.horaIngreso(), s);
        }

        return siniestroMapper.toResponse(siniestroRepository.save(s));
    }

    public List<SiniestroResponse> getSiniestrosByTaller(Long tallerId) {
        return siniestroRepository.findByTallerIdOrderByFechaCreacionDesc(tallerId).stream()
                .map(siniestroMapper::toResponse)
                .toList();
    }

    public List<SiniestroProductorResponse>getSiniestrosByProductor(Long productorId) {
        return siniestroRepository.findByProductorIdOrderByFechaCreacionDesc(productorId)
                .stream()
                .map(siniestroMapper::toResponseProductor)
                .toList();
    }

    public SiniestroDetalleResponse getSiniestroByIdAndTallerId(Long idSiniestro, Long tallerId) {
        Siniestro siniestro = siniestroRepository.findByIdAndTallerId(idSiniestro, tallerId)
                .orElseThrow(this::noEncontrado);

        return siniestroMapper.toResponseDetalle(siniestro);
    }

    public SiniestroDetalleProductorResponse getSiniestroByIdAndProductorId(Long idSiniestro, Long productorId) {
        Siniestro siniestro = siniestroRepository.findByIdAndProductorId(idSiniestro, productorId)
                .orElseThrow(this::noEncontrado);

        return siniestroMapper.toResponseDetalleProductor(siniestro);
    }

    public SiniestroDetalleResponse cambiarProductor(Long idSiniestro, CambioProductorRequest req, Long tallerId, Long usuarioId) {
        Siniestro siniestro = siniestroRepository.findByIdAndTallerId(idSiniestro, tallerId)
                .orElseThrow(this::noEncontrado);

        Productor anterior = siniestro.getProductor();
        Productor nuevo = tallerProductorService.obtenerProductorActivo(tallerId, req.productorId());

        if(mismoProductor(anterior, nuevo)){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El siniestro ya tiene ese productor");
        }

        siniestro.setProductor(nuevo);
        movimientoService.nuevoMovimiento(siniestro, null, textoCambio(anterior, nuevo), usuarioId);

        return siniestroMapper.toResponseDetalle(siniestroRepository.save(siniestro));
    }

    private ResponseStatusException noEncontrado() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Siniestro no encontrado");
    }

    private String textoCambio(Productor anterior, Productor nuevo) {
        if(anterior==null)return "Se asigno a" + nombre(nuevo) + ".";
        if(nuevo==null)return "Se quito a " + nombre(anterior) + ". Queda sin productor.";
        return "Cambio de productor: " + nombre(anterior) + " -> " + nombre(nuevo) + ".";
    }

    private Boolean mismoProductor(Productor a, Productor b){
        Long idA = a == null ? null : a.getId();
        Long idB = b == null ? null : b.getId();
        return Objects.equals(idA, idB);
    }

    private String nombre(Productor productor){
        return productor.getUsuario().getNombre() + " "  + productor.getUsuario().getApellido();
    }

    private void validarNoDuplicado(Long tallerId, Long companiaId, String nroSiniestro){
        if (siniestroRepository.existsByTallerIdAndCompaniaIdAndNroSiniestro(tallerId, companiaId, nroSiniestro)){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya cargaste este siniestro");
        }
    }

}
