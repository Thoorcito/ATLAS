package cl.duoc.atlas.service;

import cl.duoc.atlas.exception.DatosInvalidosException;
import cl.duoc.atlas.exception.RecursoNoEncontradoException;
import cl.duoc.atlas.model.AccionAuditoria;
import cl.duoc.atlas.model.Cliente;
import cl.duoc.atlas.model.Contrato;
import cl.duoc.atlas.model.EstadoContrato;
import cl.duoc.atlas.repository.ClienteRepository;
import cl.duoc.atlas.repository.ContratoRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;

/** Reglas de negocio de contratos (RF-5, RB-3, RB-5, RB-6). */
@Service
public class ContratoServiceImpl implements ContratoService {

  private static final String RECURSO = "contrato";

  private final ContratoRepository contratoRepository;
  private final ClienteRepository clienteRepository;
  private final AuditoriaService auditoriaService;
  private final Clock clock;

  public ContratoServiceImpl(
      ContratoRepository contratoRepository,
      ClienteRepository clienteRepository,
      AuditoriaService auditoriaService,
      Clock clock) {
    this.contratoRepository = contratoRepository;
    this.clienteRepository = clienteRepository;
    this.auditoriaService = auditoriaService;
    this.clock = clock;
  }

  @Override
  public List<Contrato> listarPorCliente(Long clienteId) {
    exigirClienteActivo(clienteId);
    return contratoRepository.findByClienteIdOrderByFechaTerminoAsc(clienteId);
  }

  @Override
  public Contrato obtener(Long id) {
    return contratoRepository
        .findById(id)
        .orElseThrow(() -> new RecursoNoEncontradoException(RECURSO, id));
  }

  @Override
  public Contrato crear(Long clienteId, Contrato contrato, String usuario) {
    exigirClienteActivo(clienteId);
    validar(contrato);
    contrato.setId(null);
    contrato.setClienteId(clienteId);
    Contrato creado = contratoRepository.save(contrato);
    auditoriaService.registrar(AccionAuditoria.CREAR_CONTRATO, usuario, RECURSO, creado.getId());
    return creado;
  }

  @Override
  public Contrato actualizar(Long id, Contrato cambios, String usuario) {
    Contrato actual = obtener(id);
    validar(cambios);
    actual.actualizarDesde(cambios);
    Contrato guardado = contratoRepository.save(actual);
    auditoriaService.registrar(AccionAuditoria.EDITAR_CONTRATO, usuario, RECURSO, id);
    return guardado;
  }

  @Override
  public void eliminar(Long id, String usuario) {
    Contrato actual = obtener(id);
    contratoRepository.delete(actual);
    auditoriaService.registrar(AccionAuditoria.ELIMINAR_CONTRATO, usuario, RECURSO, id);
  }

  @Override
  public EstadoContrato estado(Contrato contrato) {
    return contrato.estado(LocalDate.now(clock));
  }

  private void exigirClienteActivo(Long clienteId) {
    boolean activo = clienteRepository.findById(clienteId).filter(Cliente::isActivo).isPresent();
    if (!activo) {
      throw new RecursoNoEncontradoException("cliente", clienteId);
    }
  }

  private static void validar(Contrato contrato) {
    if (!contrato.tieneFechasValidas()) {
      throw new DatosInvalidosException(
          "La fecha de término no puede ser anterior a la fecha de inicio");
    }
    if (!contrato.tieneMontoValido()) {
      throw new DatosInvalidosException("El monto del contrato debe ser mayor que cero");
    }
  }
}
