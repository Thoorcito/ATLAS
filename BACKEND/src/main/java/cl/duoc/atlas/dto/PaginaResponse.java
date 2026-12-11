package cl.duoc.atlas.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.util.function.Function;
import org.springframework.data.domain.Page;

/**
 * Página de resultados.
 *
 * @param contenido elementos de la página
 * @param pagina número de página (desde 0)
 * @param tamano tamaño de página
 * @param totalElementos total de elementos que cumplen el filtro
 * @param totalPaginas total de páginas
 * @param <T> tipo de elemento
 */
@Schema(description = "Página de resultados")
public record PaginaResponse<T>(
    List<T> contenido, int pagina, int tamano, long totalElementos, int totalPaginas) {

  /** Copia defensiva de la lista. */
  public PaginaResponse {
    contenido = List.copyOf(contenido);
  }

  /**
   * Convierte una página de Spring Data en la respuesta de la API.
   *
   * @param pagina página del repositorio
   * @param conversor función que convierte cada elemento
   * @param <D> tipo de origen
   * @param <T> tipo de destino
   * @return página convertida
   */
  public static <D, T> PaginaResponse<T> desde(Page<D> pagina, Function<D, T> conversor) {
    return new PaginaResponse<>(
        pagina.getContent().stream().map(conversor).toList(),
        pagina.getNumber(),
        pagina.getSize(),
        pagina.getTotalElements(),
        pagina.getTotalPages());
  }
}
