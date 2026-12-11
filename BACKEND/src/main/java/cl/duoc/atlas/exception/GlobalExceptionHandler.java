package cl.duoc.atlas.exception;

import cl.duoc.atlas.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * Traduce las excepciones a respuestas HTTP claras. Los errores inesperados devuelven un mensaje
 * genérico: el detalle técnico solo queda en el log del servidor (NFR-SEG-6, CP-SEG-11).
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

  private static final Logger LOG = LoggerFactory.getLogger(GlobalExceptionHandler.class);

  /** Errores de negocio: cada excepción sabe su código HTTP (polimorfismo). */
  @ExceptionHandler(AtlasException.class)
  public ResponseEntity<ErrorResponse> manejarNegocio(
      AtlasException ex, HttpServletRequest request) {
    return respuesta(HttpStatus.valueOf(ex.estadoHttp()), ex.getMessage(), request, null);
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorResponse> manejarValidacion(
      MethodArgumentNotValidException ex, HttpServletRequest request) {
    Map<String, String> detalles = new LinkedHashMap<>();
    for (FieldError error : ex.getBindingResult().getFieldErrors()) {
      detalles.putIfAbsent(error.getField(), error.getDefaultMessage());
    }
    return respuesta(
        HttpStatus.BAD_REQUEST, "La solicitud contiene datos inválidos", request, detalles);
  }

  @ExceptionHandler({
    HttpMessageNotReadableException.class,
    MethodArgumentTypeMismatchException.class,
    MissingServletRequestParameterException.class
  })
  public ResponseEntity<ErrorResponse> manejarFormato(Exception ex, HttpServletRequest request) {
    return respuesta(
        HttpStatus.BAD_REQUEST,
        "El formato de la solicitud no es válido (revise JSON, fechas yyyy-MM-dd, números y roles)",
        request,
        null);
  }

  @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
  public ResponseEntity<ErrorResponse> manejarMetodo(
      HttpRequestMethodNotSupportedException ex, HttpServletRequest request) {
    return respuesta(HttpStatus.METHOD_NOT_ALLOWED, "Método HTTP no permitido", request, null);
  }

  @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
  public ResponseEntity<ErrorResponse> manejarTipoContenido(
      HttpMediaTypeNotSupportedException ex, HttpServletRequest request) {
    return respuesta(
        HttpStatus.UNSUPPORTED_MEDIA_TYPE,
        "El cuerpo debe enviarse como application/json",
        request,
        null);
  }

  @ExceptionHandler(NoResourceFoundException.class)
  public ResponseEntity<ErrorResponse> manejarRutaInexistente(
      NoResourceFoundException ex, HttpServletRequest request) {
    return respuesta(HttpStatus.NOT_FOUND, "El recurso solicitado no existe", request, null);
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponse> manejarInesperado(Exception ex, HttpServletRequest request) {
    LOG.error("Error inesperado en {}", request.getRequestURI(), ex);
    return respuesta(
        HttpStatus.INTERNAL_SERVER_ERROR,
        "Ocurrió un error inesperado. Intente nuevamente más tarde",
        request,
        null);
  }

  private static ResponseEntity<ErrorResponse> respuesta(
      HttpStatus estado, String mensaje, HttpServletRequest request, Map<String, String> detalles) {
    ErrorResponse cuerpo =
        new ErrorResponse(
            Instant.now(),
            estado.value(),
            estado.getReasonPhrase(),
            mensaje,
            request.getRequestURI(),
            detalles);
    return ResponseEntity.status(estado).body(cuerpo);
  }
}
