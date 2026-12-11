package cl.duoc.atlas.service;

import cl.duoc.atlas.exception.DatosInvalidosException;

/** Validación común de los parámetros de paginación de los listados. */
public final class Paginacion {

  private Paginacion() {}

  /**
   * Valida página y tamaño.
   *
   * @param pagina número de página (desde 0)
   * @param tamano elementos por página
   * @param maximo tamaño máximo permitido
   * @throws DatosInvalidosException si algún valor está fuera de rango
   */
  public static void validar(int pagina, int tamano, int maximo) {
    if (pagina < 0 || tamano < 1 || tamano > maximo) {
      throw new DatosInvalidosException(
          "La página debe ser mayor o igual a 0 y el tamaño estar entre 1 y " + maximo);
    }
  }
}
