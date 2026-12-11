package cl.duoc.atlas.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Cabeceras de seguridad HTTP en todas las respuestas del backend (A05, NFR-SEG-5).
 *
 * <ul>
 *   <li>API JSON: CSP estricta ({@code default-src 'none'}), porque no entrega HTML.
 *   <li>Documentación /docs (Swagger UI): solo recursos propios; 'unsafe-inline' únicamente en
 *       estilos, que Swagger UI necesita. Es el único lugar con esa excepción (INC-07 acotado).
 * </ul>
 *
 * <p>Se ejecuta antes que Spring Security para que también las respuestas 401 y 403 lleven las
 * cabeceras. El frontend recibe sus propias cabeceras desde nginx.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class SecurityHeadersFilter extends OncePerRequestFilter {

  /** CSP de las respuestas de la API. */
  public static final String CSP_API = "default-src 'none'; frame-ancestors 'none'";

  /** CSP de la documentación (Swagger UI). */
  public static final String CSP_DOCS =
      "default-src 'self'; script-src 'self'; style-src 'self' 'unsafe-inline'; "
          + "img-src 'self' data:; font-src 'self' data:; connect-src 'self'; "
          + "frame-ancestors 'none'; form-action 'self'; base-uri 'self'; object-src 'none'";

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {
    response.setHeader("X-Content-Type-Options", "nosniff");
    response.setHeader("X-Frame-Options", "DENY");
    response.setHeader("Content-Security-Policy", esDocumentacion(request) ? CSP_DOCS : CSP_API);
    response.setHeader("Referrer-Policy", "no-referrer");
    response.setHeader("Permissions-Policy", "geolocation=(), camera=(), microphone=()");
    response.setHeader("Cross-Origin-Opener-Policy", "same-origin");
    response.setHeader("Cross-Origin-Resource-Policy", "same-origin");
    filterChain.doFilter(request, response);
  }

  private static boolean esDocumentacion(HttpServletRequest request) {
    String ruta = request.getRequestURI();
    return ruta.startsWith("/docs")
        || ruta.startsWith("/swagger-ui")
        || ruta.startsWith("/v3/api-docs");
  }
}
