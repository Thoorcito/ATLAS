package cl.duoc.atlas.service;

import cl.duoc.atlas.model.Sesion;
import cl.duoc.atlas.model.Usuario;

/**
 * Emisión y revocación de tokens de sesión. La capa service depende de esta abstracción y no de la
 * librería JWT concreta (la implementa {@code security.JwtService}).
 */
public interface TokenService {

  /**
   * Emite un token de acceso para el usuario.
   *
   * @param usuario usuario autenticado
   * @return sesión con el token y su expiración
   */
  Sesion emitir(Usuario usuario);

  /**
   * Revoca un token antes de que expire (logout).
   *
   * @param token token a revocar
   */
  void revocar(String token);
}
