package cl.duoc.atlas.service;

import cl.duoc.atlas.model.AccionAuditoria;
import cl.duoc.atlas.model.RegistroAuditoria;
import cl.duoc.atlas.repository.AuditoriaRepository;
import java.time.Clock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

/**
 * Implementación de la auditoría (RF-6). Cada evento se guarda en la tabla {@code auditoria} y se
 * escribe también en el log "AUDITORIA" del contenedor.
 */
@Service
public class AuditoriaServiceImpl implements AuditoriaService {

  /** Tamaño máximo de página del listado de auditoría. */
  public static final int TAMANO_MAXIMO = 100;

  /** Largo máximo del nombre de usuario guardado. */
  public static final int LARGO_USUARIO = 50;

  private static final Logger LOG = LoggerFactory.getLogger("AUDITORIA");

  private final AuditoriaRepository auditoriaRepository;
  private final Clock clock;

  public AuditoriaServiceImpl(AuditoriaRepository auditoriaRepository, Clock clock) {
    this.auditoriaRepository = auditoriaRepository;
    this.clock = clock;
  }

  @Override
  public void registrar(AccionAuditoria accion, String usuario, String recurso, Long recursoId) {
    String limpio = sanitizar(usuario);
    auditoriaRepository.save(
        new RegistroAuditoria(clock.instant(), limpio, accion, recurso, recursoId));
    LOG.info("accion={} usuario={} recurso={} id={}", accion, limpio, recurso, recursoId);
  }

  @Override
  public Page<RegistroAuditoria> listar(AccionAuditoria accion, int pagina, int tamano) {
    Paginacion.validar(pagina, tamano, TAMANO_MAXIMO);
    Pageable orden =
        PageRequest.of(
            pagina,
            tamano,
            Sort.by(Sort.Direction.DESC, "fecha").and(Sort.by(Sort.Direction.DESC, "id")));
    if (accion == null) {
      return auditoriaRepository.findAll(orden);
    }
    return auditoriaRepository.findByAccion(accion, orden);
  }

  /**
   * Evita la inyección de líneas falsas en el log (CWE-117) y limita el largo del usuario, que
   * puede venir de un intento de inicio de sesión con datos arbitrarios.
   *
   * @param usuario nombre recibido
   * @return nombre seguro para guardar
   */
  static String sanitizar(String usuario) {
    if (usuario == null || usuario.isBlank()) {
      return "anonimo";
    }
    String limpio = usuario.replaceAll("[\\r\\n\\t]", "_");
    return limpio.length() > LARGO_USUARIO ? limpio.substring(0, LARGO_USUARIO) : limpio;
  }
}
