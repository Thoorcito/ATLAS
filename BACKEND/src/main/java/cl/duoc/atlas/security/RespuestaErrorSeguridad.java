package cl.duoc.atlas.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;

/**
 * Respuestas JSON claras cuando falta autenticación (401) o el rol no tiene permiso (403, por
 * ejemplo un EDITOR que intenta escribir: RB-7). Tienen la misma forma que ErrorResponse.
 */
public class RespuestaErrorSeguridad implements AuthenticationEntryPoint, AccessDeniedHandler {

  @Override
  public void commence(
      HttpServletRequest request,
      HttpServletResponse response,
      AuthenticationException authException)
      throws IOException {
    escribir(
        request,
        response,
        HttpServletResponse.SC_UNAUTHORIZED,
        "Unauthorized",
        "Debe iniciar sesión y enviar un token válido en el header Authorization");
  }

  @Override
  public void handle(
      HttpServletRequest request,
      HttpServletResponse response,
      AccessDeniedException accessDeniedException)
      throws IOException {
    escribir(
        request,
        response,
        HttpServletResponse.SC_FORBIDDEN,
        "Forbidden",
        "Su rol no tiene permiso para esta operación");
  }

  private static void escribir(
      HttpServletRequest request,
      HttpServletResponse response,
      int estado,
      String error,
      String mensaje)
      throws IOException {
    String json =
        "{\"timestamp\":\""
            + Instant.now()
            + "\",\"status\":"
            + estado
            + ",\"error\":\""
            + error
            + "\",\"message\":\""
            + mensaje
            + "\",\"path\":\""
            + escaparJson(request.getRequestURI())
            + "\"}";
    response.setStatus(estado);
    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
    response.setCharacterEncoding(StandardCharsets.UTF_8.name());
    response.getOutputStream().write(json.getBytes(StandardCharsets.UTF_8));
  }

  /**
   * Escapa un texto para incluirlo en un string JSON.
   *
   * @param texto texto original
   * @return texto con comillas, barras y caracteres de control escapados
   */
  static String escaparJson(String texto) {
    if (texto == null) {
      return "";
    }
    StringBuilder sb = new StringBuilder(texto.length());
    for (char c : texto.toCharArray()) {
      switch (c) {
        case '"' -> sb.append("\\\"");
        case '\\' -> sb.append("\\\\");
        case '<' -> sb.append("\\u003c");
        case '>' -> sb.append("\\u003e");
        default -> {
          if (c < 0x20) {
            sb.append(String.format("\\u%04x", (int) c));
          } else {
            sb.append(c);
          }
        }
      }
    }
    return sb.toString();
  }
}
