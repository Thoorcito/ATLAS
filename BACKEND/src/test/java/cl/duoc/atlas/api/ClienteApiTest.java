package cl.duoc.atlas.api;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

/** RF-4 de punta a punta, con las reglas RB-1, RB-2, RB-4 y RB-7 y los ataques A03. */
class ClienteApiTest extends ApiTestBase {

  private String admin;

  @BeforeEach
  void iniciarSesion() throws Exception {
    admin = tokenAdmin();
  }

  @Test
  @DisplayName("CP-FUN-06: crea un cliente con el RUT normalizado")
  void crear() throws Exception {
    String rut = rutNuevo();
    String conPuntos = rut.substring(0, 2) + "." + rut.substring(2, 5) + "." + rut.substring(5);
    mvc.perform(
            post("/api/v1/clientes")
                .header("Authorization", bearer(admin))
                .contentType(MediaType.APPLICATION_JSON)
                .content(clienteJson(conPuntos, "Comercial API")))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").isNumber())
        .andExpect(jsonPath("$.rut").value(rut))
        .andExpect(jsonPath("$.nombre").value("Comercial API"));
  }

  @Test
  @DisplayName("CP-FUN-07: un RUT repetido responde 409")
  void duplicado() throws Exception {
    String rut = rutNuevo();
    mvc.perform(
            post("/api/v1/clientes")
                .header("Authorization", bearer(admin))
                .contentType(MediaType.APPLICATION_JSON)
                .content(clienteJson(rut, "Primero")))
        .andExpect(status().isCreated());
    mvc.perform(
            post("/api/v1/clientes")
                .header("Authorization", bearer(admin))
                .contentType(MediaType.APPLICATION_JSON)
                .content(clienteJson(rut, "Segundo")))
        .andExpect(status().isConflict());
  }

  @Test
  @DisplayName("CP-FUN-08: un RUT con dígito verificador incorrecto responde 400")
  void rutInvalido() throws Exception {
    mvc.perform(
            post("/api/v1/clientes")
                .header("Authorization", bearer(admin))
                .contentType(MediaType.APPLICATION_JSON)
                .content(clienteJson("12.345.678-9", "RUT Malo")))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message", containsString("verificador incorrecto")));
  }

  @Test
  @DisplayName("CP-SEG-05: un script en el nombre se rechaza con 400 (A03 XSS)")
  void xss() throws Exception {
    mvc.perform(
            post("/api/v1/clientes")
                .header("Authorization", bearer(admin))
                .contentType(MediaType.APPLICATION_JSON)
                .content(clienteJson(rutNuevo(), "<script>alert(1)</script>")))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.details.nombre", containsString("El nombre solo admite letras")));
  }

  @Test
  @DisplayName("CP-FUN-09/10: busca por nombre con paginación y rechaza tamaños fuera de rango")
  void listarYBuscar() throws Exception {
    crearCliente(admin, "Zeta Busqueda Uno");
    crearCliente(admin, "Zeta Busqueda Dos");
    mvc.perform(
            get("/api/v1/clientes?nombre=busqueda&pagina=0&tamano=1")
                .header("Authorization", bearer(admin)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.contenido", hasSize(1)))
        .andExpect(jsonPath("$.totalElementos").value(2))
        .andExpect(jsonPath("$.totalPaginas").value(2));
    mvc.perform(get("/api/v1/clientes?tamano=500").header("Authorization", bearer(admin)))
        .andExpect(status().isBadRequest());
  }

  @Test
  @DisplayName("CP-SEG-07: una inyección SQL en el buscador no expone clientes")
  void inyeccionSql() throws Exception {
    crearCliente(admin, "Cliente Protegido");
    mvc.perform(
            get("/api/v1/clientes")
                .param("nombre", "' OR '1'='1")
                .header("Authorization", bearer(admin)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.contenido", hasSize(0)));
    mvc.perform(get("/api/v1/clientes/1 OR 1=1").header("Authorization", bearer(admin)))
        .andExpect(status().isBadRequest());
  }

  @Test
  @DisplayName("CP-FUN-10: obtiene y actualiza un cliente")
  void obtenerYActualizar() throws Exception {
    long id = crearCliente(admin, "Antes");
    mvc.perform(get("/api/v1/clientes/" + id).header("Authorization", bearer(admin)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.nombre").value("Antes"));
    mvc.perform(
            put("/api/v1/clientes/" + id)
                .header("Authorization", bearer(admin))
                .contentType(MediaType.APPLICATION_JSON)
                .content(clienteJson(rutNuevo(), "Despues")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.nombre").value("Despues"));
  }

  @Test
  @DisplayName("CP-FUN-01: eliminar exige confirmación y es lógica")
  void eliminar() throws Exception {
    long id = crearCliente(admin, "Para Eliminar");
    mvc.perform(delete("/api/v1/clientes/" + id).header("Authorization", bearer(admin)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message", containsString("confirmar=true")));
    mvc.perform(
            delete("/api/v1/clientes/" + id + "?confirmar=true")
                .header("Authorization", bearer(admin)))
        .andExpect(status().isNoContent());
    mvc.perform(get("/api/v1/clientes/" + id).header("Authorization", bearer(admin)))
        .andExpect(status().isNotFound());
    mvc.perform(get("/api/v1/clientes/" + id + "/contratos").header("Authorization", bearer(admin)))
        .andExpect(status().isNotFound());
  }

  @Test
  @DisplayName("CP-FUN-05 / CP-SEG-01: el EDITOR lee pero no puede escribir (403)")
  void permisosEditor() throws Exception {
    long id = crearCliente(admin, "Visible Editor");
    String editor = tokenEditor();
    mvc.perform(get("/api/v1/clientes/" + id).header("Authorization", bearer(editor)))
        .andExpect(status().isOk());
    mvc.perform(
            post("/api/v1/clientes")
                .header("Authorization", bearer(editor))
                .contentType(MediaType.APPLICATION_JSON)
                .content(clienteJson(rutNuevo(), "Intento Editor")))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.status").value(403));
    mvc.perform(
            delete("/api/v1/clientes/" + id + "?confirmar=true")
                .header("Authorization", bearer(editor)))
        .andExpect(status().isForbidden());
  }
}
