package cl.duoc.atlas.exception;

/** El recurso solicitado no existe o fue eliminado (404 Not Found). */
public class RecursoNoEncontradoException extends AtlasException {

  private static final long serialVersionUID = 1L;

  /**
   * Crea la excepción.
   *
   * @param recurso tipo de recurso (cliente, contrato, usuario)
   * @param id id buscado
   */
  public RecursoNoEncontradoException(String recurso, Long id) {
    super("No se encontró el " + recurso + " con id " + id);
  }

  @Override
  public int estadoHttp() {
    return 404;
  }
}
