package cl.duoc.atlas.service;

import cl.duoc.atlas.exception.DatosInvalidosException;
import cl.duoc.atlas.exception.RecursoDuplicadoException;
import cl.duoc.atlas.exception.RecursoNoEncontradoException;
import cl.duoc.atlas.model.AccionAuditoria;
import cl.duoc.atlas.model.Cliente;
import cl.duoc.atlas.model.Rut;
import cl.duoc.atlas.repository.ClienteRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

/** Reglas de negocio de clientes (RF-4, RB-1, RB-2, RB-4). */
@Service
public class ClienteServiceImpl implements ClienteService {

  /** Tamaño máximo de página permitido. */
  public static final int TAMANO_MAXIMO = 50;

  private static final String RECURSO = "cliente";

  private final ClienteRepository clienteRepository;
  private final AuditoriaService auditoriaService;

  public ClienteServiceImpl(
      ClienteRepository clienteRepository, AuditoriaService auditoriaService) {
    this.clienteRepository = clienteRepository;
    this.auditoriaService = auditoriaService;
  }

  @Override
  public Page<Cliente> listar(String nombre, int pagina, int tamano) {
    Paginacion.validar(pagina, tamano, TAMANO_MAXIMO);
    String filtro = nombre == null ? "" : nombre.trim();
    return clienteRepository.findByActivoTrueAndNombreContainingIgnoreCase(
        filtro, PageRequest.of(pagina, tamano, Sort.by("nombre")));
  }

  @Override
  public Cliente obtener(Long id) {
    return clienteRepository
        .findById(id)
        .filter(Cliente::isActivo)
        .orElseThrow(() -> new RecursoNoEncontradoException(RECURSO, id));
  }

  @Override
  public Cliente crear(Cliente cliente, String usuario) {
    String rut = validarRut(cliente.getRut());
    if (clienteRepository.findByRut(rut).isPresent()) {
      throw new RecursoDuplicadoException("Ya existe un cliente con el RUT " + rut);
    }
    cliente.setId(null);
    cliente.setRut(rut);
    cliente.setActivo(true);
    Cliente creado = clienteRepository.save(cliente);
    auditoriaService.registrar(AccionAuditoria.CREAR_CLIENTE, usuario, RECURSO, creado.getId());
    return creado;
  }

  @Override
  public Cliente actualizar(Long id, Cliente cambios, String usuario) {
    Cliente actual = obtener(id);
    String rut = validarRut(cambios.getRut());
    boolean rutDeOtro =
        clienteRepository.findByRut(rut).filter(otro -> !otro.getId().equals(id)).isPresent();
    if (rutDeOtro) {
      throw new RecursoDuplicadoException("Ya existe un cliente con el RUT " + rut);
    }
    cambios.setRut(rut);
    actual.actualizarDesde(cambios);
    Cliente guardado = clienteRepository.save(actual);
    auditoriaService.registrar(AccionAuditoria.EDITAR_CLIENTE, usuario, RECURSO, id);
    return guardado;
  }

  @Override
  public void eliminar(Long id, boolean confirmado, String usuario) {
    if (!confirmado) {
      throw new DatosInvalidosException(
          "Debe confirmar la eliminación enviando el parámetro confirmar=true");
    }
    Cliente actual = obtener(id);
    actual.setActivo(false);
    clienteRepository.save(actual);
    auditoriaService.registrar(AccionAuditoria.ELIMINAR_CLIENTE, usuario, RECURSO, id);
  }

  private static String validarRut(String rut) {
    if (!Rut.esValido(rut)) {
      throw new DatosInvalidosException("El RUT no es válido (dígito verificador incorrecto)");
    }
    return Rut.normalizar(rut);
  }
}
