package cl.duoc.atlas.api;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.duoc.atlas.config.ClockConfig;
import com.jayway.jsonpath.JsonPath;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;

/** RF-5 de punta a punta con las reglas RB-3, RB-5 y RB-6. */
class ContratoApiTest extends ApiTestBase {

  private static final LocalDate HOY = LocalDate.now(ClockConfig.ZONA);

  private String admin;
  private long clienteId;

  @BeforeEach
  void preparar() throws Exception {
    admin = tokenAdmin();
    clienteId = crearCliente(admin, "Cliente Contratos");
  }

  private static String contratoJson(LocalDate inicio, LocalDate termino, String monto) {
    return """
        {"titulo":"Contrato API","descripcion":"Prueba","fechaInicio":"%s",
         "fechaTermino":"%s","monto":%s}"""
        .formatted(inicio, termino, monto);
  }

  private ResultActions crear(LocalDate inicio, LocalDate termino, String monto) throws Exception {
    return mvc.perform(
        post("/api/v1/clientes/" + clienteId + "/contratos")
            .header("Authorization", bearer(admin))
            .contentType(MediaType.APPLICATION_JSON)
            .content(contratoJson(inicio, termino, monto)));
  }

  @Test
  @DisplayName("CP-FUN-11 / CP-FUN-02: crea contratos y calcula su estado")
  void estados() throws Exception {
    crear(HOY.minusDays(30), HOY.plusDays(200), "1500000")
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.estado").value("ACTIVO"))
        .andExpect(jsonPath("$.clienteId").value(clienteId))
        .andExpect(jsonPath("$.monto").value(1500000));
    crear(HOY.minusDays(30), HOY.plusDays(10), "1000")
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.estado").value("POR_VENCER"));
    crear(HOY.minusDays(30), HOY.minusDays(1), "1000")
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.estado").value("EXPIRADO"));
    mvc.perform(
            get("/api/v1/clientes/" + clienteId + "/contratos")
                .header("Authorization", bearer(tokenEditor())))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$", hasSize(3)))
        .andExpect(jsonPath("$[0].estado").value("EXPIRADO"));
  }

  @Test
  @DisplayName("CP-FUN-12: fecha de término anterior al inicio o mal escrita responde 400")
  void fechasInvalidas() throws Exception {
    crear(HOY, HOY.minusDays(1), "1000")
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message", containsString("no puede ser anterior")));
    mvc.perform(
            post("/api/v1/clientes/" + clienteId + "/contratos")
                .header("Authorization", bearer(admin))
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"titulo":"X","fechaInicio":"31-12-2026","fechaTermino":"2027-01-01",
                     "monto":10}"""))
        .andExpect(status().isBadRequest());
  }

  @Test
  @DisplayName("CP-FUN-13: un monto cero responde 400 y uno ausente también")
  void montoInvalido() throws Exception {
    crear(HOY, HOY.plusDays(5), "0")
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message", containsString("mayor que cero")));
    crear(HOY, HOY.plusDays(5), "null")
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.details.monto").exists());
  }

  @Test
  @DisplayName("obtiene, actualiza y elimina un contrato; el EDITOR no puede editarlo")
  void cicloDeVida() throws Exception {
    MvcResult creado = crear(HOY, HOY.plusDays(100), "5000").andReturn();
    long id = ((Number) JsonPath.read(cuerpo(creado), "$.id")).longValue();

    mvc.perform(get("/api/v1/contratos/" + id).header("Authorization", bearer(admin)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.titulo").value("Contrato API"));
    mvc.perform(
            put("/api/v1/contratos/" + id)
                .header("Authorization", bearer(tokenEditor()))
                .contentType(MediaType.APPLICATION_JSON)
                .content(contratoJson(HOY, HOY.plusDays(10), "1")))
        .andExpect(status().isForbidden());
    mvc.perform(
            put("/api/v1/contratos/" + id)
                .header("Authorization", bearer(admin))
                .contentType(MediaType.APPLICATION_JSON)
                .content(contratoJson(HOY, HOY.plusDays(10), "7777")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.estado").value("POR_VENCER"));
    mvc.perform(delete("/api/v1/contratos/" + id).header("Authorization", bearer(admin)))
        .andExpect(status().isNoContent());
    mvc.perform(get("/api/v1/contratos/" + id).header("Authorization", bearer(admin)))
        .andExpect(status().isNotFound());
  }

  @Test
  @DisplayName("no se pueden crear contratos para un cliente inexistente")
  void clienteInexistente() throws Exception {
    mvc.perform(
            post("/api/v1/clientes/999999/contratos")
                .header("Authorization", bearer(admin))
                .contentType(MediaType.APPLICATION_JSON)
                .content(contratoJson(HOY, HOY.plusDays(5), "10")))
        .andExpect(status().isNotFound());
  }
}
