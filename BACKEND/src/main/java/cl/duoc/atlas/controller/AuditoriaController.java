package cl.duoc.atlas.controller;

import cl.duoc.atlas.dto.AuditoriaResponse;
import cl.duoc.atlas.dto.PaginaResponse;
import cl.duoc.atlas.model.AccionAuditoria;
import cl.duoc.atlas.service.AuditoriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Consulta del registro de auditoría (RF-6). Solo ADMIN. */
@RestController
@RequestMapping("/api/v1/auditoria")
@Tag(name = "Auditoría", description = "Registro de acciones del sistema (RF-6)")
public class AuditoriaController {

  private final AuditoriaService auditoriaService;

  public AuditoriaController(AuditoriaService auditoriaService) {
    this.auditoriaService = auditoriaService;
  }

  @GetMapping
  @Operation(summary = "Lista los eventos de auditoría del más reciente al más antiguo")
  @ApiResponse(responseCode = "200", description = "Página de eventos")
  @ApiResponse(responseCode = "403", description = "El rol no es ADMIN")
  public PaginaResponse<AuditoriaResponse> listar(
      @RequestParam(required = false) AccionAuditoria accion,
      @RequestParam(defaultValue = "0") int pagina,
      @RequestParam(defaultValue = "20") int tamano) {
    return PaginaResponse.desde(
        auditoriaService.listar(accion, pagina, tamano), AuditoriaResponse::desde);
  }
}
