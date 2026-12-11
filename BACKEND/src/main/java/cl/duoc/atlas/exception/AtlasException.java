package cl.duoc.atlas.exception;

/**
 * Excepción base de las reglas de negocio de Atlas.
 *
 * <p>Cada subclase indica el código HTTP con que debe responder la API (polimorfismo): el manejador
 * global no necesita conocer cada tipo de error.
 */
public abstract class AtlasException extends RuntimeException {

  private static final long serialVersionUID = 1L;

  /**
   * Crea la excepción con un mensaje claro para el usuario.
   *
   * @param mensaje mensaje en español, sin detalles internos
   */
  protected AtlasException(String mensaje) {
    super(mensaje);
  }

  /**
   * Código HTTP asociado al error.
   *
   * @return código de estado HTTP
   */
  public abstract int estadoHttp();
}
