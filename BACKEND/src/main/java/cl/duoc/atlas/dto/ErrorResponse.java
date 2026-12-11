package cl.duoc.atlas.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.Map;

/**
 * Error devuelto por la API: mensaje claro en español y nunca trazas internas (NFR-SEG-6).
 *
 * @param timestamp instante del error
 * @param status código HTTP
 * @param error nombre del código HTTP
 * @param message mensaje para el usuario
 * @param path ruta solicitada
 * @param details errores por campo (solo en validaciones)
 */
@Schema(description = "Error de la API")
public record ErrorResponse(
    Instant timestamp,
    int status,
    String error,
    String message,
    String path,
    Map<String, String> details) {

  /** Copia defensiva del mapa de detalles. */
  public ErrorResponse {
    details = details == null ? Map.of() : Map.copyOf(details);
  }
}
