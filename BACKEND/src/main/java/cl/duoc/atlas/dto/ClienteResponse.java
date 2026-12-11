package cl.duoc.atlas.dto;

import cl.duoc.atlas.model.Cliente;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Cliente devuelto por la API.
 *
 * @param id id
 * @param rut RUT normalizado
 * @param nombre nombre o razón social
 * @param descripcion descripción
 * @param direccion dirección
 * @param email correo
 * @param telefono teléfono
 */
@Schema(description = "Cliente devuelto por la API")
public record ClienteResponse(
    Long id,
    String rut,
    String nombre,
    String descripcion,
    String direccion,
    String email,
    String telefono) {

  /**
   * Convierte un cliente del modelo en la respuesta de la API.
   *
   * @param cliente cliente
   * @return respuesta
   */
  public static ClienteResponse desde(Cliente cliente) {
    return new ClienteResponse(
        cliente.getId(),
        cliente.getRut(),
        cliente.getNombre(),
        cliente.getDescripcion(),
        cliente.getDireccion(),
        cliente.getEmail(),
        cliente.getTelefono());
  }
}
