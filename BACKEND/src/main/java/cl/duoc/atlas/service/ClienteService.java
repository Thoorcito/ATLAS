package cl.duoc.atlas.service;

import cl.duoc.atlas.model.Cliente;
import org.springframework.data.domain.Page;

/** Gestión de clientes (RF-4). */
public interface ClienteService {

  /**
   * Lista los clientes activos filtrando por nombre, con paginación.
   *
   * @param nombre texto a buscar en el nombre (puede ser null)
   * @param pagina página desde 0
   * @param tamano elementos por página
   * @return página de clientes ordenada por nombre
   */
  Page<Cliente> listar(String nombre, int pagina, int tamano);

  /**
   * Obtiene un cliente activo.
   *
   * @param id id del cliente
   * @return el cliente
   */
  Cliente obtener(Long id);

  /**
   * Crea un cliente validando el RUT (RB-1) y que no esté repetido (RB-2).
   *
   * @param cliente datos del cliente
   * @param usuario usuario que ejecuta la acción (auditoría)
   * @return cliente creado
   */
  Cliente crear(Cliente cliente, String usuario);

  /**
   * Actualiza un cliente activo.
   *
   * @param id id del cliente
   * @param cambios nuevos datos
   * @param usuario usuario que ejecuta la acción (auditoría)
   * @return cliente actualizado
   */
  Cliente actualizar(Long id, Cliente cambios, String usuario);

  /**
   * Elimina lógicamente un cliente; exige confirmación explícita (RB-4).
   *
   * @param id id del cliente
   * @param confirmado true si el usuario confirmó
   * @param usuario usuario que ejecuta la acción (auditoría)
   */
  void eliminar(Long id, boolean confirmado, String usuario);
}
