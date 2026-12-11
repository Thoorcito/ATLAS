package cl.duoc.atlas.api;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

/** RF-1 de punta a punta: login, bloqueo, token inválido, logout y usuario desactivado. */
class AutenticacionApiTest extends ApiTestBase {

  private static String login(String usuario, String clave) {
    return """
        {"nombreUsuario":"%s","contrasena":"%s"}"""
        .formatted(usuario, clave);
  }

  @Test
  @DisplayName("CP-FUN-03: el ADMIN inicia sesión y recibe un JWT Bearer")
  void loginAdmin() throws Exception {
    mvc.perform(
            post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(login("admin", CLAVE_ADMIN)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.accessToken").isNotEmpty())
        .andExpect(jsonPath("$.tipo").value("Bearer"))
        .andExpect(jsonPath("$.usuario").value("admin"))
        .andExpect(jsonPath("$.rol").value("ADMIN"));
  }

  @Test
  @DisplayName("CP-SEG-02: contraseña incorrecta responde 401 con mensaje genérico")
  void contrasenaIncorrecta() throws Exception {
    mvc.perform(
            post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(login("editor", "Incorrecta#123")))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.message", containsString("Usuario o contrase")));
  }

  @Test
  @DisplayName("CP-SEG-02: login sin datos responde 400 con el detalle por campo")
  void loginSinDatos() throws Exception {
    mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON).content("{}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.details.nombreUsuario").exists())
        .andExpect(jsonPath("$.details.contrasena").exists());
  }

  @Test
  @DisplayName("CP-SEG-03: el sexto intento tras cinco fallos responde 429")
  void bloqueo() throws Exception {
    for (int i = 0; i < 5; i++) {
      mvc.perform(
              post("/api/v1/auth/login")
                  .contentType(MediaType.APPLICATION_JSON)
                  .content(login("bloqueo.api", "Mala#Clave" + i)))
          .andExpect(status().isUnauthorized());
    }
    mvc.perform(
            post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(login("bloqueo.api", "Otra#Clave99")))
        .andExpect(status().isTooManyRequests())
        .andExpect(jsonPath("$.message", containsString("Demasiados intentos fallidos")));
  }

  @Test
  @DisplayName("CP-SEG-04: sin token o con token alterado la API responde 401")
  void sinTokenOAlterado() throws Exception {
    mvc.perform(get("/api/v1/clientes")).andExpect(status().isUnauthorized());
    String alterado = tokenAdmin() + "x";
    mvc.perform(get("/api/v1/clientes").header("Authorization", bearer(alterado)))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.status").value(401));
  }

  @Test
  @DisplayName("CP-FUN-04: después del logout el token queda revocado")
  void logoutRevoca() throws Exception {
    String token = tokenAdmin();
    mvc.perform(post("/api/v1/auth/logout").header("Authorization", bearer(token)))
        .andExpect(status().isNoContent());
    mvc.perform(get("/api/v1/clientes").header("Authorization", bearer(token)))
        .andExpect(status().isUnauthorized());
  }

  @Test
  @DisplayName("CP-FUN-17: al desactivar un usuario sus tokens dejan de servir y no puede entrar")
  void usuarioDesactivado() throws Exception {
    String admin = tokenAdmin();
    MvcResult creado =
        mvc.perform(
                post("/api/v1/usuarios")
                    .header("Authorization", bearer(admin))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        """
                        {"nombreUsuario":"temporal.api","nombreCompleto":"Usuario Temporal",
                         "contrasena":"Temporal#2027x","rol":"EDITOR"}"""))
            .andExpect(status().isCreated())
            .andReturn();
    long id = ((Number) JsonPath.read(cuerpo(creado), "$.id")).longValue();
    String tokenTemporal = token("temporal.api", "Temporal#2027x");
    mvc.perform(get("/api/v1/clientes").header("Authorization", bearer(tokenTemporal)))
        .andExpect(status().isOk());

    mvc.perform(
            patch("/api/v1/usuarios/" + id + "/estado")
                .header("Authorization", bearer(admin))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"activo\":false}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.activo").value(false));

    mvc.perform(get("/api/v1/clientes").header("Authorization", bearer(tokenTemporal)))
        .andExpect(status().isUnauthorized());
    mvc.perform(
            post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(login("temporal.api", "Temporal#2027x")))
        .andExpect(status().isUnauthorized());
  }
}
