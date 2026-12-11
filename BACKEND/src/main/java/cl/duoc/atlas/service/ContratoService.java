package cl.duoc.atlas.service;

import cl.duoc.atlas.model.Contrato;
import cl.duoc.atlas.model.EstadoContrato;
import java.util.List;

/** Gestión de contratos (RF-5). */
public interface ContratoService {

  /**
   * Lista los contratos de un cliente activo.
   *
   * @param clienteId id del cliente
   * @return contratos ordenados por fecha de término
   */
  List<Contrato> listarPorCliente(Long clienteId);

  /**
   * Obtiene un contrato.
   *
   * @param id id del contrato
   * @return el contrato
   */
  Contrato obtener(Long id);

  /**
   * Crea un contrato para un cliente activo (RB-5, RB-6).
   *
   * @param clienteId id del cliente
   * @param contrato datos del contrato
   * @param usuario usuario que ejecuta la acción (auditoría)
   * @return contrato creado
   */
  Contrato crear(Long clienteId, Contrato contrato, String usuario);

  /**
   * Actualiza un contrato. El cliente asociado no cambia.
   *
   * @param id id del contrato
   * @param cambios nuevos datos
   * @param usuario usuario que ejecuta la acción (auditoría)
   * @return contrato actualizado
   */
  Contrato actualizar(Long id, Contrato cambios, String usuario);

  /**
   * Elimina un contrato.
   *
   * @param id id del contrato
   * @param usuario usuario que ejecuta la acción (auditoría)
   */
  void eliminar(Long id, String usuario);

  /**
   * Calcula el estado actual del contrato (RB-3).
   *
   * @param contrato contrato
   * @return estado a la fecha de hoy
   */
  EstadoContrato estado(Contrato contrato);
}
