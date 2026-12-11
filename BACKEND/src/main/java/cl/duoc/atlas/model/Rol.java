package cl.duoc.atlas.model;

/**
 * Roles del sistema (NFR-SEG-4, mínimo privilegio).
 *
 * <ul>
 *   <li>ADMIN: lectura y escritura de clientes y contratos; gestiona usuarios y ve la auditoría.
 *   <li>EDITOR: solo lectura de clientes y contratos (RB-7).
 * </ul>
 */
public enum Rol {
  ADMIN,
  EDITOR
}
