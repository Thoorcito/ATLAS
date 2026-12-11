package cl.duoc.atlas.dto;

import cl.duoc.atlas.model.Contrato;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Datos para crear o actualizar un contrato (RF-5). La coherencia de fechas (RB-5) y el monto mayor
 * que cero (RB-6) se validan en la capa service.
 *
 * @param titulo título
 * @param descripcion descripción opcional
 * @param fechaInicio fecha de inicio (yyyy-MM-dd)
 * @param fechaTermino fecha de término (yyyy-MM-dd)
 * @param monto monto total en pesos chilenos
 */
@Schema(description = "Datos para crear o actualizar un contrato")
public record ContratoRequest(
    @NotBlank(message = "El título es obligatorio")
        @Size(max = 120, message = "El título no puede superar 120 caracteres")
        @Pattern(regexp = "^[^<>]*$", message = "El título no puede contener < ni >")
        @Schema(example = "Suministro anual 2027")
        String titulo,
    @Size(max = 500, message = "La descripción no puede superar 500 caracteres")
        @Pattern(regexp = "^[^<>]*$", message = "La descripción no puede contener < ni >")
        @Schema(example = "Entrega mensual de insumos")
        String descripcion,
    @NotNull(message = "La fecha de inicio es obligatoria") @Schema(example = "2027-01-01")
        LocalDate fechaInicio,
    @NotNull(message = "La fecha de término es obligatoria") @Schema(example = "2027-12-31")
        LocalDate fechaTermino,
    @NotNull(message = "El monto es obligatorio")
        @Digits(
            integer = 12,
            fraction = 2,
            message = "El monto admite hasta 12 enteros y 2 decimales")
        @Schema(example = "1500000")
        BigDecimal monto) {

  /**
   * Convierte la solicitud en un contrato del modelo.
   *
   * @return contrato nuevo (sin id ni cliente)
   */
  public Contrato aModelo() {
    return new Contrato(titulo, descripcion, fechaInicio, fechaTermino, monto);
  }
}
