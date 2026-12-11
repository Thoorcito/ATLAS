package cl.duoc.atlas.dto;

import cl.duoc.atlas.model.Rol;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Datos para registrar un usuario (RF-2). La política de contraseñas se valida en la capa service.
 *
 * @param nombreUsuario nombre de inicio de sesión
 * @param nombreCompleto nombre de la persona
 * @param contrasena contraseña inicial
 * @param rol rol asignado (ADMIN o EDITOR)
 */
@Schema(description = "Datos para registrar un usuario")
public record UsuarioRequest(
    @NotBlank(message = "El nombre de usuario es obligatorio")
        @Pattern(
            regexp = "^[a-zA-Z0-9._-]{3,30}$",
            message =
                "El nombre de usuario debe tener entre 3 y 30 caracteres: letras, números, punto,"
                    + " guion o guion bajo")
        @Schema(example = "mperez")
        String nombreUsuario,
    @NotBlank(message = "El nombre completo es obligatorio")
        @Size(
            min = 3,
            max = 100,
            message = "El nombre completo debe tener entre 3 y 100 caracteres")
        @Pattern(
            regexp = "^[\\p{L} .'-]+$",
            message = "El nombre completo solo admite letras, espacios y los signos . ' -")
        @Schema(example = "María Pérez")
        String nombreCompleto,
    @NotBlank(message = "La contraseña es obligatoria")
        @Size(max = 72, message = "La contraseña no puede superar 72 caracteres")
        @Schema(example = "Clave#Segura2027")
        String contrasena,
    @NotNull(message = "El rol es obligatorio (ADMIN o EDITOR)") @Schema(example = "EDITOR")
        Rol rol) {}
