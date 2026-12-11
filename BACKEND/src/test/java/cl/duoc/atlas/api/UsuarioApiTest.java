package cl.duoc.atlas.api;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;

/** RF-2 (registro) y RF-3 (administración de usuarios), solo para ADMIN. */
class UsuarioApiTest extends ApiTestBase {

  private String admin;

  @BeforeEach
  void iniciarSesion() throws Exception {
    admin = tokenAdmin();
  }

  private static String usuarioJson(String nombre, String clave, String rol) {
    return """
        {"nombreUsuario":"%s","nombreCompleto":"Persona de Prueba","contrasena":"%s","rol":"%s"}"""
        .formatted(nombre, clave, rol);
  }

  private ResultActions registrar(String token, String json) throws Exception {
    return mvc.perform(
        post("/api/v1/usuarios")
            .header("Authorization", bearer(token))
            .contentType(MediaType.APPLICATION_JSON)
            .content(json));
  }

  @Test
  @DisplayName("CP-FUN-14: el ADMIN registra un usuario que luego puede iniciar sesión")
  void registrar() throws Exception {
    registrar(admin, usuarioJson("nuevo.editor", "Nuevo#Editor2027", "EDITOR"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.nombreUsuario").value("nuevo.editor"))
        .andExpect(jsonPath("$.rol").value("EDITOR"))
        .andExpect(jsonPath("$.activo").value(true))
        .andExpect(jsonPath("$.hashContrasena").doesNotExist())
        .andExpect(jsonPath("$.contrasena").doesNotExist());

    String tokenNuevo = token("nuevo.editor", "Nuevo#Editor2027");
    mvc.perform(get("/api/v1/clientes").header("Authorization", bearer(tokenNuevo)))
        .andExpect(status().isOk());
  }

  @Test
  @DisplayName("CP-FUN-15: una contraseña débil se rechaza con 400")
  void contrasenaDebil() throws Exception {
    registrar(admin, usuarioJson("debil.uno", "corta", "EDITOR"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message", containsString("no cumple la pol")));
  }

  @Test
  @DisplayName("CP-FUN-16: un nombre de usuario repetido responde 409")
  void duplicado() throws Exception {
    registrar(admin, usuarioJson("repetido", "Clave#Segura2027", "EDITOR"))
        .andExpect(status().isCreated());
    registrar(admin, usuarioJson("repetido", "Clave#Segura2027", "EDITOR"))
        .andExpect(status().isConflict());
  }

  @Test
  @DisplayName("un rol inexistente responde 400")
  void rolInvalido() throws Exception {
    registrar(admin, usuarioJson("rol.malo", "RolMalo#2027xx", "SUPERADMIN"))
        .andExpect(status().isBadRequest());
  }

  @Test
  @DisplayName("CP-SEG-09: el EDITOR no puede ver ni registrar usuarios (403)")
  void editorSinAcceso() throws Exception {
    String editor = tokenEditor();
    mvc.perform(get("/api/v1/usuarios").header("Authorization", bearer(editor)))
        .andExpect(status().isForbidden());
    registrar(editor, usuarioJson("intento", "Intento#2027xx", "ADMIN"))
        .andExpect(status().isForbidden());
  }

  @Test
  @DisplayName("CP-FUN-18: el ADMIN no puede desactivar su propia cuenta")
  void noSeDesactivaASiMismo() throws Exception {
    MvcResult lista =
        mvc.perform(get("/api/v1/usuarios").header("Authorization", bearer(admin)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[*].nombreUsuario", hasItem("admin")))
            .andReturn();
    List<Integer> ids = JsonPath.read(cuerpo(lista), "$[?(@.nombreUsuario == 'admin')].id");

    mvc.perform(
            patch("/api/v1/usuarios/" + ids.get(0) + "/estado")
                .header("Authorization", bearer(admin))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"activo\":false}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message", containsString("propia cuenta")));
  }

  @Test
  @DisplayName("cambiar el estado sin indicar activo responde 400; un id inexistente, 404")
  void cambioEstadoInvalido() throws Exception {
    mvc.perform(
            patch("/api/v1/usuarios/1/estado")
                .header("Authorization", bearer(admin))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
        .andExpect(status().isBadRequest());
    mvc.perform(
            patch("/api/v1/usuarios/999999/estado")
                .header("Authorization", bearer(admin))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"activo\":true}"))
        .andExpect(status().isNotFound());
  }
}
