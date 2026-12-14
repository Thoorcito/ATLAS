package cl.duoc.atlas.e2e.support;

import java.time.Duration;
import java.util.List;
import java.util.Optional;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoAlertPresentException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Selectores y acciones de la interfaz de Atlas, en un solo lugar (patrón del lab S14).
 *
 * <p>Los steps expresan la intención del negocio; si cambia el HTML solo se ajusta esta clase.
 * Todas las esperas son explícitas (WebDriverWait), nunca Thread.sleep.
 */
public final class Ui {

  // ---- Páginas ----
  public static final String PAGINA_LOGIN = "/index.html";
  public static final String PAGINA_CLIENTES = "/clientes.html";
  public static final String PAGINA_CONTRATOS = "/contratos.html";
  public static final String PAGINA_USUARIOS = "/usuarios.html";
  public static final String PAGINA_AUDITORIA = "/auditoria.html";

  // ---- Login ----
  public static final By USUARIO = By.id("usuario");
  public static final By CONTRASENA = By.id("contrasena");
  public static final By BTN_INGRESAR = By.id("btn-ingresar");

  // ---- Encabezado ----
  public static final By ROL_ACTUAL = By.id("rol-actual");
  public static final By BTN_SALIR = By.id("btn-salir");
  public static final By NAV_USUARIOS = By.id("nav-usuarios");
  public static final By NAV_AUDITORIA = By.id("nav-auditoria");

  // ---- Clientes ----
  public static final By FILTRO = By.id("filtro");
  public static final By BTN_BUSCAR = By.id("btn-buscar");
  public static final By FILAS_CLIENTES = By.cssSelector("#tabla-clientes tbody tr");
  public static final By SIN_RESULTADOS = By.id("sin-resultados");
  public static final By SECCION_NUEVO = By.id("seccion-nuevo");
  public static final By MENSAJE_FORM = By.id("mensaje-form");
  public static final By BTN_GUARDAR = By.id("btn-guardar");
  public static final By BTN_ELIMINAR = By.cssSelector(".btn-eliminar");
  public static final By VER_CONTRATOS = By.cssSelector(".ver-contratos");
  public static final By DIALOGO = By.cssSelector("#dialogo-confirmar[open]");
  public static final By BTN_CONFIRMAR = By.id("btn-confirmar-eliminar");
  public static final By BTN_CANCELAR = By.id("btn-cancelar-eliminar");
  public static final By MENSAJES = By.cssSelector(".mensaje");

  // ---- Contratos ----
  public static final By FILAS_CONTRATOS = By.cssSelector("#tabla-contratos tbody tr");
  public static final By SECCION_NUEVO_CONTRATO = By.id("seccion-nuevo-contrato");
  public static final By MENSAJE_FORM_CONTRATO = By.id("mensaje-form-contrato");
  public static final By BTN_GUARDAR_CONTRATO = By.id("btn-guardar-contrato");

  // ---- Usuarios ----
  public static final By FILAS_USUARIOS = By.cssSelector("#tabla-usuarios tbody tr");
  public static final By MENSAJE_FORM_USUARIO = By.id("mensaje-form-usuario");
  public static final By FORM_USUARIO = By.id("form-usuario");
  public static final By BTN_REGISTRAR_USUARIO = By.id("btn-registrar-usuario");

  // ---- Auditoría ----
  public static final By FILTRO_ACCION = By.id("filtro-accion");
  public static final By BTN_FILTRAR = By.id("btn-filtrar");
  public static final By FILAS_AUDITORIA = By.cssSelector("#tabla-auditoria tbody tr");
  public static final By TABLA_AUDITORIA = By.id("tabla-auditoria");

  private Ui() {}

  private static WebDriver d() {
    return Navegador.actual();
  }

  public static WebDriverWait espera() {
    return new WebDriverWait(d(), Duration.ofSeconds(15));
  }

  public static void abrir(String ruta) {
    d().get(Config.atlasUrl() + ruta);
  }

  public static void escribir(By campo, String texto) {
    WebElement e = espera().until(ExpectedConditions.visibilityOfElementLocated(campo));
    e.clear();
    e.sendKeys(texto);
  }

  public static void clic(By elemento) {
    clicElemento(espera().until(ExpectedConditions.elementToBeClickable(elemento)));
  }

  /**
   * Centra el elemento en la ventana antes del clic. En Chrome headless el área visible real es
   * menor que la que informa el navegador, y los botones al final de la página quedaban fuera de
   * ella (ElementClickInterceptedException "not clickable at point"). El desplazamiento se hace con
   * behavior 'instant' porque Bootstrap activa scroll-behavior: smooth y, con desplazamiento suave,
   * el clic ocurría antes de que la página terminara de moverse. Se agrega un espacio vacío al final
   * del body, solo durante la prueba, para que también las páginas cortas puedan desplazarse. Si
   * otro elemento real tapara el botón, Selenium igual lo detectaría ("Other element would receive
   * the click").
   */
  public static void clicElemento(WebElement elemento) {
    js(
        "if (!document.getElementById('e2e-espacio')) {"
            + " const d = document.createElement('div'); d.id = 'e2e-espacio';"
            + " d.style.height = '600px'; document.body.appendChild(d); }"
            + " arguments[0].scrollIntoView({behavior: 'instant', block: 'center', inline: 'nearest'});",
        elemento);
    elemento.click();
  }

  public static String urlActual() {
    return d().getCurrentUrl();
  }

  public static void esperarUrl(String fragmento) {
    espera().until(ExpectedConditions.urlContains(fragmento));
  }

  public static Object js(String script, Object... args) {
    return ((JavascriptExecutor) d()).executeScript(script, args);
  }

  public static Object jsAsincrono(String script, Object... args) {
    return ((JavascriptExecutor) d()).executeAsyncScript(script, args);
  }

  /** Espera a que la página termine de cargar datos de la API (atributo data-cargando). */
  public static void esperarCarga() {
    espera()
        .until(
            drv ->
                "false"
                    .equals(
                        ((JavascriptExecutor) drv)
                            .executeScript("return document.body.dataset.cargando;")));
  }

  // ---- Acciones de negocio ----

  public static void login(String usuario, String contrasena) {
    escribir(USUARIO, usuario);
    escribir(CONTRASENA, contrasena);
    limpiarMensajes();
    clic(BTN_INGRESAR);
  }

  /** Oculta los mensajes previos para que la siguiente espera solo vea mensajes nuevos. */
  public static void limpiarMensajes() {
    js(
        "document.querySelectorAll('.mensaje').forEach(m => { m.hidden = true;"
            + " m.textContent = ''; });");
  }

  /** Espera hasta que algún mensaje visible contenga el texto indicado. */
  public static void esperarMensajeQueContiene(String texto) {
    espera()
        .withMessage("No apareció un mensaje que contenga: " + texto)
        .until(
            drv ->
                drv.findElements(MENSAJES).stream()
                    .anyMatch(m -> m.isDisplayed() && m.getText().contains(texto)));
  }

  public static void buscar(String texto) {
    escribir(FILTRO, texto);
    clic(BTN_BUSCAR);
    esperarCarga();
  }

  public static List<WebElement> filasClientes() {
    return d().findElements(FILAS_CLIENTES);
  }

  public static Optional<WebElement> filaCliente(String nombre) {
    return filasClientes().stream()
        .filter(f -> f.findElement(By.cssSelector(".col-nombre")).getText().equals(nombre))
        .findFirst();
  }

  public static void completarCliente(String rut, String nombre, String telefono) {
    escribir(By.id("rut"), rut);
    escribir(By.id("nombre"), nombre);
    escribir(By.id("email"), "e2e@atlas.cl");
    escribir(By.id("telefono"), telefono);
    escribir(By.id("direccion"), "Av. Prueba 123, Santiago");
    escribir(By.id("descripcion"), "Creado por la suite E2E");
  }

  /** Envía el formulario y espera la respuesta (mensaje de éxito o de error). */
  public static void guardarCliente() {
    limpiarMensajes();
    clic(BTN_GUARDAR);
    espera().until(ExpectedConditions.visibilityOfElementLocated(MENSAJE_FORM));
  }

  public static String textoFormulario() {
    return d().findElement(SECCION_NUEVO).getText();
  }

  public static void pedirEliminar(String nombre) {
    WebElement fila =
        filaCliente(nombre)
            .orElseThrow(() -> new AssertionError("No se encontró el cliente " + nombre));
    clicElemento(fila.findElement(BTN_ELIMINAR));
    espera().until(ExpectedConditions.visibilityOfElementLocated(DIALOGO));
  }

  public static String estadoContrato(String titulo) {
    return d().findElements(FILAS_CONTRATOS).stream()
        .filter(f -> f.findElement(By.cssSelector(".col-titulo")).getText().equals(titulo))
        .map(f -> f.findElement(By.cssSelector(".col-estado")).getText())
        .findFirst()
        .orElseThrow(() -> new AssertionError("No se encontró el contrato " + titulo));
  }

  /**
   * Completa y envía el formulario de contratos. Las fechas se asignan por JavaScript en formato
   * ISO para no depender del idioma del navegador en los campos type="date".
   */
  public static void registrarContrato(
      String titulo, String fechaInicio, String fechaTermino, String monto) {
    escribir(By.id("titulo"), titulo);
    js(
        "document.getElementById('fechaInicio').value = arguments[0];"
            + "document.getElementById('fechaTermino').value = arguments[1];",
        fechaInicio,
        fechaTermino);
    escribir(By.id("monto"), monto);
    limpiarMensajes();
    clic(BTN_GUARDAR_CONTRATO);
    espera().until(ExpectedConditions.visibilityOfElementLocated(MENSAJE_FORM_CONTRATO));
  }

  public static String textoFormularioContrato() {
    return d().findElement(SECCION_NUEVO_CONTRATO).getText();
  }

  // ---- Usuarios ----

  public static void registrarUsuario(String nombre, String contrasena, String rol) {
    escribir(By.id("nombreUsuario"), nombre);
    escribir(By.id("nombreCompleto"), "Usuario de Prueba Automatizada");
    escribir(By.id("contrasenaNueva"), contrasena);
    new Select(d().findElement(By.id("rol")))
        .selectByValue(rol);
    limpiarMensajes();
    clic(BTN_REGISTRAR_USUARIO);
    espera().until(ExpectedConditions.visibilityOfElementLocated(MENSAJE_FORM_USUARIO));
  }

  public static Optional<WebElement> filaUsuario(String nombre) {
    return d().findElements(FILAS_USUARIOS).stream()
        .filter(f -> f.findElement(By.cssSelector(".col-usuario")).getText().equals(nombre))
        .findFirst();
  }

  public static String textoFormularioUsuario() {
    return d().findElement(FORM_USUARIO).findElement(By.xpath("..")).getText();
  }

  // ---- Auditoría ----

  public static void filtrarAuditoria(String accion) {
    new Select(d().findElement(FILTRO_ACCION))
        .selectByValue(accion);
    clic(BTN_FILTRAR);
    esperarCarga();
  }

  public static List<WebElement> filasAuditoria() {
    return d().findElements(FILAS_AUDITORIA);
  }

  // ---- Alertas y sesión ----

  /** Reemplaza alert/confirm/prompt para registrar si algún script intenta usarlos. */
  public static void vigilarAlertas() {
    js(
        "window.__alertas = [];"
            + "['alert','confirm','prompt'].forEach(f => { window[f] = (m) => {"
            + " window.__alertas.push(String(m)); return null; }; });");
  }

  public static boolean huboAlertas() {
    try {
      d().switchTo().alert();
      return true;
    } catch (NoAlertPresentException e) {
      Object registradas = js("return (window.__alertas || []).length;");
      return registradas instanceof Number n && n.intValue() > 0;
    }
  }

  /** JWT de la sesión actual (sessionStorage), para verificar la revocación contra la API. */
  public static String tokenActual() {
    Object t =
        js(
            "const s = sessionStorage.getItem('atlas.sesion');"
                + " return s ? JSON.parse(s).token : null;");
    return t == null ? null : t.toString();
  }
}
