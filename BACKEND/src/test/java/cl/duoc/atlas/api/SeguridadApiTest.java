package cl.duoc.atlas.api;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

/** Controles transversales: cabeceras (A05), errores sin trazas (NFR-SEG-6), docs y salud. */
class SeguridadApiTest extends ApiTestBase {

  @Test
  @DisplayName("CP-SEG-08: las respuestas de la API llevan cabeceras de seguridad, incluso las 401")
  void cabeceras() throws Exception {
    mvc.perform(get("/api/v1/clientes"))
        .andExpect(status().isUnauthorized())
        .andExpect(header().string("Content-Security-Policy", containsString("default-src 'none'")))
        .andExpect(header().string("X-Frame-Options", "DENY"))
        .andExpect(header().string("X-Content-Type-Options", "nosniff"))
        .andExpect(header().string("Referrer-Policy", "no-referrer"));
  }

  @Test
  @DisplayName("CP-USA-02: la documentación está en /docs y el contrato en /v3/api-docs")
  void documentacion() throws Exception {
    mvc.perform(get("/docs")).andExpect(status().is3xxRedirection());
    mvc.perform(get("/v3/api-docs"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("/api/v1/clientes")))
        .andExpect(header().string("Content-Security-Policy", containsString("script-src 'self'")));
  }

  @Test
  @DisplayName("el estado de salud es público y no muestra detalles internos")
  void salud() throws Exception {
    mvc.perform(get("/actuator/health"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("UP"))
        .andExpect(jsonPath("$.components").doesNotExist());
  }

  @Test
  @DisplayName("CP-SEG-11: método no permitido responde 405 sin detalles internos")
  void metodoNoPermitido() throws Exception {
    mvc.perform(patch("/api/v1/clientes/1").header("Authorization", bearer(tokenAdmin())))
        .andExpect(status().isMethodNotAllowed())
        .andExpect(content().string(not(containsString("Exception"))))
        .andExpect(content().string(not(containsString("org.springframework"))));
  }

  @Test
  @DisplayName("un cuerpo que no es JSON responde 415 y uno mal formado 400")
  void formatoInvalido() throws Exception {
    String admin = tokenAdmin();
    mvc.perform(
            post("/api/v1/clientes")
                .header("Authorization", bearer(admin))
                .contentType(MediaType.TEXT_PLAIN)
                .content("hola"))
        .andExpect(status().isUnsupportedMediaType());
    mvc.perform(
            post("/api/v1/clientes")
                .header("Authorization", bearer(admin))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{no es json"))
        .andExpect(status().isBadRequest())
        .andExpect(content().string(not(containsString("Exception"))));
  }

  @Test
  @DisplayName("las rutas no declaradas se niegan (denyAll)")
  void rutasNoDeclaradas() throws Exception {
    mvc.perform(get("/api/v2/secreto").header("Authorization", bearer(tokenAdmin())))
        .andExpect(status().isForbidden());
    mvc.perform(get("/actuator/env")).andExpect(status().isUnauthorized());
  }
}
