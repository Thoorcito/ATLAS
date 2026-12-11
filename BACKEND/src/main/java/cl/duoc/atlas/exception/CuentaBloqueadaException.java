package cl.duoc.atlas.exception;

/** Cuenta bloqueada temporalmente por intentos fallidos (429 Too Many Requests, CP-SEG-03). */
public class CuentaBloqueadaException extends AtlasException {

  private static final long serialVersionUID = 1L;

  /**
   * Crea la excepción.
   *
   * @param minutos minutos que dura el bloqueo
   */
  public CuentaBloqueadaException(long minutos) {
    super(
        "Demasiados intentos fallidos. La cuenta está bloqueada por "
            + minutos
            + " minutos; intente más tarde");
  }

  @Override
  public int estadoHttp() {
    return 429;
  }
}
