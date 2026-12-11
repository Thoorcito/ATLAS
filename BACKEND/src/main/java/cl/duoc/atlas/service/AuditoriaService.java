package cl.duoc.atlas.service;

import cl.duoc.atlas.model.AccionAuditoria;
import cl.duoc.atlas.model.RegistroAuditoria;
import org.springframework.data.domain.Page;

/** Registro y consulta de la auditoría del sistema (RF-6). */
public interface AuditoriaService {

  /**
   * Registra un evento sin datos personales de clientes.
   *
   * @param accion acción realizada
   * @param usuario usuario que la ejecutó
   * @param recurso tipo de recurso afectado (puede ser null)
   * @param recursoId id del recurso (puede ser null)
   */
  void registrar(AccionAuditoria accion, String usuario, String recurso, Long recursoId);

  /**
   * Lista los eventos del más reciente al más antiguo.
   *
   * @param accion filtro opcional por acción (null = todas)
   * @param pagina página desde 0
   * @param tamano elementos por página
   * @return página de eventos
   */
  Page<RegistroAuditoria> listar(AccionAuditoria accion, int pagina, int tamano);
}
