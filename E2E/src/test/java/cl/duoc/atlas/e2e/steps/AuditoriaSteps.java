package cl.duoc.atlas.e2e.steps;

import static org.assertj.core.api.Assertions.assertThat;

import cl.duoc.atlas.e2e.support.Contexto;
import cl.duoc.atlas.e2e.support.Navegador;
import cl.duoc.atlas.e2e.support.Ui;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Entonces;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

/** Steps del registro de auditoría (RF-6, uc06). */
public class AuditoriaSteps {

  @Cuando("abro la auditoría filtrada por la acción {string}")
  public void abrirAuditoriaFiltrada(String accion) {
    Ui.abrir(Ui.PAGINA_AUDITORIA);
    Ui.esperarCarga();
    Ui.filtrarAuditoria(accion);
  }

  @Entonces("el primer evento es {string} del usuario {string}")
  public void primerEvento(String accion, String usuario) {
    List<WebElement> filas = Ui.filasAuditoria();
    assertThat(filas).as("eventos de auditoría").isNotEmpty();
    WebElement primera = filas.get(0);
    assertThat(primera.findElement(By.cssSelector(".col-accion")).getText()).isEqualTo(accion);
    assertThat(primera.findElement(By.cssSelector(".col-usuario")).getText()).isEqualTo(usuario);
    assertThat(primera.findElement(By.cssSelector(".col-recurso-id")).getText()).isNotBlank();
  }

  @Entonces("la auditoría no muestra el nombre del cliente {string}")
  public void sinDatosPersonales(String alias) {
    String nombre = Contexto.nombreReal(alias);
    String tabla = Navegador.actual().findElement(Ui.TABLA_AUDITORIA).getText();
    assertThat(tabla).doesNotContain(nombre).doesNotContain("e2e@atlas.cl");
  }
}
