package cl.duoc.atlas.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

/**
 * Cambio de estado de un usuario (RF-3).
 *
 * @param activo true para activar, false para desactivar
 */
@Schema(description = "Cambio de estado de un usuario")
public record EstadoUsuarioRequest(
    @NotNull(message = "Debe indicar si el usuario queda activo (true o false)")
        @Schema(example = "false")
        Boolean activo) {}
