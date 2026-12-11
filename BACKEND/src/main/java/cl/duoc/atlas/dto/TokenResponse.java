package cl.duoc.atlas.dto;

import cl.duoc.atlas.model.Sesion;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

/**
 * Token de acceso emitido al iniciar sesión.
 *
 * @param accessToken JWT firmado
 * @param tipo tipo de token (Bearer)
 * @param expiraEn instante de expiración
 * @param usuario nombre de usuario
 * @param rol rol del usuario
 */
@Schema(description = "Token de acceso emitido al iniciar sesión")
public record TokenResponse(
    String accessToken, String tipo, Instant expiraEn, String usuario, String rol) {

  /**
   * Convierte la sesión del modelo en la respuesta de la API.
   *
   * @param sesion sesión emitida
   * @return respuesta con el token
   */
  public static TokenResponse desde(Sesion sesion) {
    return new TokenResponse(
        sesion.token(), "Bearer", sesion.expiraEn(), sesion.nombreUsuario(), sesion.rol().name());
  }
}
