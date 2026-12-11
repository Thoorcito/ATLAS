package cl.duoc.atlas.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.duoc.atlas.model.Rut;
import com.jayway.jsonpath.JsonPath;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

/**
 * Base de las pruebas de integración de la API: levanta la aplicación completa (controllers,
 * seguridad, services, JPA y Flyway) sobre H2 en modo MySQL.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
abstract class ApiTestBase {

  protected static final String CLAVE_ADMIN = "Admin#Atlas2026";
  protected static final String CLAVE_EDITOR = "Editor#Atlas2026";

  private static final AtomicInteger SECUENCIA =
      new AtomicInteger(30_000_000 + ThreadLocalRandom.current().nextInt(1_000_000));

  @Autowired protected MockMvc mvc;

  /** Cuerpo de la respuesta leído como UTF-8. */
  protected static String cuerpo(MvcResult resultado) throws Exception {
    return resultado.getResponse().getContentAsString(StandardCharsets.UTF_8);
  }

  protected String token(String usuario, String clave) throws Exception {
    MvcResult r =
        mvc.perform(
                post("/api/v1/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        """
                        {"nombreUsuario":"%s","contrasena":"%s"}"""
                            .formatted(usuario, clave)))
            .andExpect(status().isOk())
            .andReturn();
    return JsonPath.read(cuerpo(r), "$.accessToken");
  }

  protected String tokenAdmin() throws Exception {
    return token("admin", CLAVE_ADMIN);
  }

  protected String tokenEditor() throws Exception {
    return token("editor", CLAVE_EDITOR);
  }

  protected static String bearer(String token) {
    return "Bearer " + token;
  }

  /** RUT válido y distinto en cada llamada, para que las pruebas no dependan entre sí. */
  protected static String rutNuevo() {
    String cuerpo = String.valueOf(SECUENCIA.incrementAndGet());
    return cuerpo + "-" + Rut.calcularDigito(cuerpo);
  }

  protected static String clienteJson(String rut, String nombre) {
    return """
        {"rut":"%s","nombre":"%s","descripcion":"Prueba","direccion":"Av. Prueba 123",
         "email":"prueba@atlas.cl","telefono":"+56912345678"}"""
        .formatted(rut, nombre);
  }

  /** Crea un cliente como ADMIN y devuelve su id. */
  protected long crearCliente(String tokenAdmin, String nombre) throws Exception {
    MvcResult r =
        mvc.perform(
                post("/api/v1/clientes")
                    .header("Authorization", bearer(tokenAdmin))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(clienteJson(rutNuevo(), nombre)))
            .andExpect(status().isCreated())
            .andReturn();
    return ((Number) JsonPath.read(cuerpo(r), "$.id")).longValue();
  }
}
