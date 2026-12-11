package cl.duoc.atlas.controller;

import cl.duoc.atlas.dto.EstadoUsuarioRequest;
import cl.duoc.atlas.dto.UsuarioRequest;
import cl.duoc.atlas.dto.UsuarioResponse;
import cl.duoc.atlas.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Registro (RF-2) y administración (RF-3) de usuarios. Solo ADMIN. */
@RestController
@RequestMapping("/api/v1/usuarios")
@Tag(name = "Usuarios", description = "Registro y administración de usuarios (RF-2, RF-3)")
public class UsuarioController {

  private final UsuarioService usuarioService;

  public UsuarioController(UsuarioService usuarioService) {
    this.usuarioService = usuarioService;
  }

  @GetMapping
  @Operation(summary = "Lista los usuarios (sin contraseñas)")
  @ApiResponse(responseCode = "200", description = "Usuarios registrados")
  @ApiResponse(responseCode = "403", description = "El rol no es ADMIN")
  public List<UsuarioResponse> listar() {
    return usuarioService.listar().stream().map(UsuarioResponse::desde).toList();
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  @Operation(summary = "Registra un usuario con contraseña segura")
  @ApiResponse(responseCode = "201", description = "Usuario creado")
  @ApiResponse(responseCode = "400", description = "Datos inválidos o contraseña débil")
  @ApiResponse(responseCode = "409", description = "Nombre de usuario repetido")
  public UsuarioResponse registrar(
      @Valid @RequestBody UsuarioRequest request, Principal principal) {
    return UsuarioResponse.desde(
        usuarioService.registrar(
            request.nombreUsuario(),
            request.nombreCompleto(),
            request.contrasena(),
            request.rol(),
            principal.getName()));
  }

  @PatchMapping("/{id}/estado")
  @Operation(summary = "Activa o desactiva un usuario")
  @ApiResponse(responseCode = "200", description = "Estado actualizado")
  @ApiResponse(responseCode = "400", description = "Intento de desactivar la propia cuenta")
  @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
  public UsuarioResponse cambiarEstado(
      @PathVariable Long id,
      @Valid @RequestBody EstadoUsuarioRequest request,
      Principal principal) {
    return UsuarioResponse.desde(
        usuarioService.cambiarEstado(id, request.activo(), principal.getName()));
  }
}
