package cl.duoc.atlas.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

/** RF-6: las acciones quedan auditadas, sin datos personales, y solo el ADMIN las consulta. */
class AuditoriaApiTest extends ApiTestBase {

  @Test
  @DisplayName("CP-FUN-19: crear un cliente queda en la auditoría con usuario e id")
  void registraCreacionDeCliente() throws Exception {
    String admin = tokenAdmin();
    long id = crearCliente(admin, "Cliente Auditado");

    MvcResult r =
        mvc.perform(
                get("/api/v1/auditoria?accion=CREAR_CLIENTE&tamano=100")
                    .header("Authorization", bearer(admin)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.contenido[*].accion", everyItem(is("CREAR_CLIENTE"))))
            .andExpect(jsonPath("$.contenido[*].recursoId", hasItem((int) id)))
            .andExpect(jsonPath("$.contenido[0].usuario").value("admin"))
            .andReturn();
    String json = cuerpo(r);
    assertThat(json).doesNotContain("Cliente Auditado").doesNotContain("prueba@atlas.cl");
  }

  @Test
  @DisplayName("CP-FUN-20: los inicios de sesión fallidos quedan registrados")
  void registraLoginFallido() throws Exception {
    mvc.perform(
            post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nombreUsuario\":\"auditado.falla\",\"contrasena\":\"Mala#123456\"}"))
        .andExpect(status().isUnauthorized());

    MvcResult r =
        mvc.perform(
                get("/api/v1/auditoria?accion=LOGIN_FALLIDO&tamano=100")
                    .header("Authorization", bearer(tokenAdmin())))
            .andExpect(status().isOk())
            .andReturn();
    List<String> usuarios = JsonPath.read(cuerpo(r), "$.contenido[*].usuario");
    assertThat(usuarios).contains("auditado.falla");
  }

  @Test
  @DisplayName("una acción inexistente en el filtro responde 400")
  void accionInvalida() throws Exception {
    mvc.perform(
            get("/api/v1/auditoria?accion=BORRAR_TODO")
                .header("Authorization", bearer(tokenAdmin())))
        .andExpect(status().isBadRequest());
  }

  @Test
  @DisplayName("CP-SEG-09: el EDITOR no puede ver la auditoría (403) y sin sesión es 401")
  void soloAdmin() throws Exception {
    mvc.perform(get("/api/v1/auditoria").header("Authorization", bearer(tokenEditor())))
        .andExpect(status().isForbidden());
    mvc.perform(get("/api/v1/auditoria")).andExpect(status().isUnauthorized());
  }
}
