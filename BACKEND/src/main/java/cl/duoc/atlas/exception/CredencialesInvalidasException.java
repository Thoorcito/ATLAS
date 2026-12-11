package cl.duoc.atlas.exception;

/**
 * Usuario o contraseña incorrectos (401). El mensaje es genérico a propósito: no revela si el
 * usuario existe (CP-SEG-02).
 */
public class CredencialesInvalidasException extends AtlasException {

  private static final long serialVersionUID = 1L;

  public CredencialesInvalidasException() {
    super("Usuario o contraseña incorrectos");
  }

  @Override
  public int estadoHttp() {
    return 401;
  }
}
