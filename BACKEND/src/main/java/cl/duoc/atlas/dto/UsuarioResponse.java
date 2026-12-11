package cl.duoc.atlas.dto;

import cl.duoc.atlas.model.Usuario;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

/**
 * Usuario devuelto por la API. Nunca incluye el hash de la contraseña.
 *
 * @param id id
 * @param nombreUsuario nombre de inicio de sesión
 * @param nombreCompleto nombre de la persona
 * @param rol rol
 * @param activo si puede iniciar sesión
 * @param creadoEn fecha de creación
 */
@Schema(description = "Usuario devuelto por la API (sin contraseña)")
public record UsuarioResponse(
    Long id,
    String nombreUsuario,
    String nombreCompleto,
    String rol,
    boolean activo,
    Instant creadoEn) {

  /**
   * Convierte un usuario del modelo en la respuesta de la API.
   *
   * @param usuario usuario
   * @return respuesta sin datos sensibles
   */
  public static UsuarioResponse desde(Usuario usuario) {
    return new UsuarioResponse(
        usuario.getId(),
        usuario.getNombreUsuario(),
        usuario.getNombreCompleto(),
        usuario.getRol().name(),
        usuario.isActivo(),
        usuario.getCreadoEn());
  }
}
