package cl.duoc.atlas.e2e.steps;

import static org.assertj.core.api.Assertions.assertThat;

import cl.duoc.atlas.e2e.support.Contexto;
import cl.duoc.atlas.e2e.support.Ui;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

/** Steps de registro (RF-2) y administración (RF-3) de usuarios (uc05). */
public class UsuarioSteps {

  private void abrirUsuarios() {
    Ui.abrir(Ui.PAGINA_USUARIOS);
    Ui.esperarCarga();
  }

  @Cuando("registro un usuario nuevo {string} con la contraseña {string} y el rol {string}")
  public void registrarUsuario(String alias, String contrasena, String rol) {
    abrirUsuarios();
    Ui.registrarUsuario(Contexto.usuarioNuevo(alias), contrasena, rol);
  }

  @Dado("que existe un usuario {string} con la contraseña {string}")
  public void existeUsuario(String alias, String contrasena) {
    registrarUsuario(alias, contrasena, "EDITOR");
    Ui.esperarMensajeQueContiene("registrado correctamente");
  }

  @Entonces("el formulario de usuarios muestra el error {string}")
  public void formularioUsuarioMuestraError(String texto) {
    Ui.espera()
        .withMessage("El formulario de usuarios no mostró el error: " + texto)
        .until(d -> Ui.textoFormularioUsuario().contains(texto));
  }

  @Entonces("el usuario {string} aparece en el listado de usuarios como {string}")
  public void usuarioApareceComo(String alias, String estado) {
    String nombre = Contexto.nombreReal(alias);
    abrirUsuarios();
    WebElement fila =
        Ui.filaUsuario(nombre)
            .orElseThrow(() -> new AssertionError("No se encontró el usuario " + nombre));
    assertThat(fila.findElement(By.cssSelector(".col-estado")).getText()).isEqualTo(estado);
  }

  @Cuando("desactivo al usuario {string}")
  public void desactivar(String alias) {
    String nombre = Contexto.nombreReal(alias);
    abrirUsuarios();
    WebElement fila =
        Ui.filaUsuario(nombre)
            .orElseThrow(() -> new AssertionError("No se encontró el usuario " + nombre));
    Ui.limpiarMensajes();
    Ui.clicElemento(fila.findElement(By.cssSelector(".btn-cambiar-estado")));
    Ui.esperarMensajeQueContiene("desactivado correctamente");
    Ui.esperarCarga();
  }
}
