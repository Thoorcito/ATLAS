package cl.duoc.atlas.exception;

/** Datos que no cumplen una regla de negocio (400 Bad Request). */
public class DatosInvalidosException extends AtlasException {

  private static final long serialVersionUID = 1L;

  public DatosInvalidosException(String mensaje) {
    super(mensaje);
  }

  @Override
  public int estadoHttp() {
    return 400;
  }
}
