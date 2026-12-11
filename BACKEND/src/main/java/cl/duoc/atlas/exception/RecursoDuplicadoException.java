package cl.duoc.atlas.exception;

/** Ya existe un recurso con el mismo identificador de negocio (409 Conflict). */
public class RecursoDuplicadoException extends AtlasException {

  private static final long serialVersionUID = 1L;

  public RecursoDuplicadoException(String mensaje) {
    super(mensaje);
  }

  @Override
  public int estadoHttp() {
    return 409;
  }
}
