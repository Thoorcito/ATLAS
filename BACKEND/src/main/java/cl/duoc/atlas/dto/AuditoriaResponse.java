package cl.duoc.atlas.dto;

import cl.duoc.atlas.model.RegistroAuditoria;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

/**
 * Evento de auditoría devuelto por la API (RF-6).
 *
 * @param id id del evento
 * @param fecha instante
 * @param usuario usuario que ejecutó la acción
 * @param accion acción
 * @param recurso tipo de recurso
 * @param recursoId id del recurso
 */
@Schema(description = "Evento de auditoría")
public record AuditoriaResponse(
    Long id, Instant fecha, String usuario, String accion, String recurso, Long recursoId) {

  /**
   * Convierte un evento del modelo en la respuesta de la API.
   *
   * @param registro evento
   * @return respuesta
   */
  public static AuditoriaResponse desde(RegistroAuditoria registro) {
    return new AuditoriaResponse(
        registro.getId(),
        registro.getFecha(),
        registro.getUsuario(),
        registro.getAccion().name(),
        registro.getRecurso(),
        registro.getRecursoId());
  }
}
