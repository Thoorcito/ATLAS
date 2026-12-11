package cl.duoc.atlas.service;

import cl.duoc.atlas.model.Sesion;

/** Inicio y cierre de sesión (RF-1). */
public interface AuthService {

  /**
   * Inicia sesión.
   *
   * @param nombreUsuario nombre de usuario
   * @param contrasena contraseña en claro (solo se compara con el hash)
   * @return sesión con el JWT de acceso
   */
  Sesion login(String nombreUsuario, String contrasena);

  /**
   * Cierra la sesión revocando el token.
   *
   * @param token JWT de acceso
   * @param nombreUsuario usuario autenticado
   */
  void logout(String token, String nombreUsuario);
}
