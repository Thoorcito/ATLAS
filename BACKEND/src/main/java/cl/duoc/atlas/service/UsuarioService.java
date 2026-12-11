package cl.duoc.atlas.service;

import cl.duoc.atlas.model.Rol;
import cl.duoc.atlas.model.Usuario;
import java.util.List;

/** Registro (RF-2) y administración (RF-3) de usuarios internos. */
public interface UsuarioService {

  /**
   * Lista todos los usuarios ordenados por nombre de usuario.
   *
   * @return usuarios registrados
   */
  List<Usuario> listar();

  /**
   * Registra un usuario nuevo con su contraseña cifrada con bcrypt.
   *
   * @param nombreUsuario nombre de inicio de sesión
   * @param nombreCompleto nombre de la persona
   * @param contrasena contraseña en claro (debe cumplir la política)
   * @param rol rol asignado
   * @param actor administrador que ejecuta la acción (auditoría)
   * @return usuario creado
   */
  Usuario registrar(
      String nombreUsuario, String nombreCompleto, String contrasena, Rol rol, String actor);

  /**
   * Activa o desactiva un usuario. Un administrador no puede desactivar su propia cuenta.
   *
   * @param id id del usuario
   * @param activo nuevo estado
   * @param actor administrador que ejecuta la acción (auditoría)
   * @return usuario actualizado
   */
  Usuario cambiarEstado(Long id, boolean activo, String actor);
}
