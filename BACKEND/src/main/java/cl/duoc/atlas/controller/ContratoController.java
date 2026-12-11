package cl.duoc.atlas.controller;

import cl.duoc.atlas.dto.ContratoRequest;
import cl.duoc.atlas.dto.ContratoResponse;
import cl.duoc.atlas.model.Contrato;
import cl.duoc.atlas.service.ContratoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Contratos de cada cliente con su estado calculado (RF-5). */
@RestController
@RequestMapping("/api/v1")
@Tag(name = "Contratos", description = "Contratos de cada cliente con su estado (RF-5)")
public class ContratoController {

  private final ContratoService contratoService;

  public ContratoController(ContratoService contratoService) {
    this.contratoService = contratoService;
  }

  @GetMapping("/clientes/{clienteId}/contratos")
  @Operation(summary = "Lista los contratos de un cliente con su estado")
  @ApiResponse(responseCode = "200", description = "Contratos del cliente")
  @ApiResponse(responseCode = "404", description = "Cliente no encontrado")
  public List<ContratoResponse> listar(@PathVariable Long clienteId) {
    return contratoService.listarPorCliente(clienteId).stream().map(this::respuesta).toList();
  }

  @PostMapping("/clientes/{clienteId}/contratos")
  @ResponseStatus(HttpStatus.CREATED)
  @Operation(summary = "Crea un contrato para el cliente (solo ADMIN)")
  @ApiResponse(responseCode = "201", description = "Contrato creado")
  @ApiResponse(responseCode = "400", description = "Datos, fechas o monto inválidos")
  @ApiResponse(responseCode = "404", description = "Cliente no encontrado")
  public ContratoResponse crear(
      @PathVariable Long clienteId,
      @Valid @RequestBody ContratoRequest request,
      Principal principal) {
    return respuesta(contratoService.crear(clienteId, request.aModelo(), principal.getName()));
  }

  @GetMapping("/contratos/{id}")
  @Operation(summary = "Obtiene un contrato con su estado")
  @ApiResponse(responseCode = "200", description = "Contrato encontrado")
  @ApiResponse(responseCode = "404", description = "Contrato no encontrado")
  public ContratoResponse obtener(@PathVariable Long id) {
    return respuesta(contratoService.obtener(id));
  }

  @PutMapping("/contratos/{id}")
  @Operation(summary = "Actualiza un contrato (solo ADMIN)")
  @ApiResponse(responseCode = "200", description = "Contrato actualizado")
  @ApiResponse(responseCode = "404", description = "Contrato no encontrado")
  public ContratoResponse actualizar(
      @PathVariable Long id, @Valid @RequestBody ContratoRequest request, Principal principal) {
    return respuesta(contratoService.actualizar(id, request.aModelo(), principal.getName()));
  }

  @DeleteMapping("/contratos/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  @Operation(summary = "Elimina un contrato (solo ADMIN)")
  @ApiResponse(responseCode = "204", description = "Contrato eliminado")
  @ApiResponse(responseCode = "404", description = "Contrato no encontrado")
  public void eliminar(@PathVariable Long id, Principal principal) {
    contratoService.eliminar(id, principal.getName());
  }

  private ContratoResponse respuesta(Contrato contrato) {
    return ContratoResponse.desde(contrato, contratoService.estado(contrato));
  }
}
