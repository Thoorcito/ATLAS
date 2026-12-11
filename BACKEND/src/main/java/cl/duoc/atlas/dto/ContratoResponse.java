package cl.duoc.atlas.dto;

import cl.duoc.atlas.model.Contrato;
import cl.duoc.atlas.model.EstadoContrato;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Contrato devuelto por la API con su estado calculado.
 *
 * @param id id
 * @param clienteId id del cliente
 * @param titulo título
 * @param descripcion descripción
 * @param fechaInicio fecha de inicio
 * @param fechaTermino fecha de término
 * @param monto monto total
 * @param estado estado calculado a la fecha de hoy
 */
@Schema(description = "Contrato devuelto por la API")
public record ContratoResponse(
    Long id,
    Long clienteId,
    String titulo,
    String descripcion,
    LocalDate fechaInicio,
    LocalDate fechaTermino,
    BigDecimal monto,
    EstadoContrato estado) {

  /**
   * Convierte un contrato del modelo en la respuesta de la API.
   *
   * @param contrato contrato
   * @param estado estado calculado
   * @return respuesta
   */
  public static ContratoResponse desde(Contrato contrato, EstadoContrato estado) {
    return new ContratoResponse(
        contrato.getId(),
        contrato.getClienteId(),
        contrato.getTitulo(),
        contrato.getDescripcion(),
        contrato.getFechaInicio(),
        contrato.getFechaTermino(),
        contrato.getMonto(),
        estado);
  }
}
