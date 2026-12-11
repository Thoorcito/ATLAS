package cl.duoc.atlas.security;

import static org.assertj.core.api.Assertions.assertThat;

import cl.duoc.atlas.model.Rol;
import cl.duoc.atlas.model.Sesion;
import cl.duoc.atlas.model.Usuario;
import cl.duoc.atlas.service.RelojAjustable;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** NFR-SEG-9: JWT firmado, de 15 minutos y revocable. */
class JwtServiceTest {

  private static final String SECRETO =
      "dGhpcy1pcy1hLXRlc3Qtc2VjcmV0LWZvci1hdGxhcy1lZnQtMzJieXRlcyE=";

  private RelojAjustable reloj;
  private JwtService jwt;
  private Usuario admin;

  @BeforeEach
  void preparar() {
    reloj = new RelojAjustable(Instant.parse("2026-12-10T15:00:00Z"));
    jwt = new JwtService(SECRETO, 15, reloj);
    admin = new Usuario("admin", "Administrador", "$h", Rol.ADMIN, reloj.instant());
  }

  @Test
  @DisplayName("emite un token válido de 15 minutos con el usuario y su rol")
  void emiteYValida() {
    Sesion sesion = jwt.emitir(admin);

    assertThat(sesion.expiraEn()).isEqualTo(reloj.instant().plus(Duration.ofMinutes(15)));
    assertThat(jwt.getDuracion()).isEqualTo(Duration.ofMinutes(15));
    TokenValido valido = jwt.validar(sesion.token()).orElseThrow();
    assertThat(valido.nombreUsuario()).isEqualTo("admin");
    assertThat(valido.rol()).isEqualTo("ADMIN");
    assertThat(valido.jti()).isNotBlank();
  }

  @Test
  @DisplayName("CP-SEG-04: un token alterado, vacío o firmado con otra clave no es válido")
  void rechazaTokensInvalidos() {
    String token = jwt.emitir(admin).token();
    JwtService otro = new JwtService("", 15, reloj);

    assertThat(jwt.validar(token + "x")).isEmpty();
    assertThat(jwt.validar("")).isEmpty();
    assertThat(jwt.validar(null)).isEmpty();
    assertThat(jwt.validar("no-es-un-jwt")).isEmpty();
    assertThat(otro.validar(token)).isEmpty();
  }

  @Test
  @DisplayName("un token expira a los 15 minutos")
  void expira() {
    String token = jwt.emitir(admin).token();

    reloj.avanzar(Duration.ofMinutes(14));
    assertThat(jwt.validar(token)).isPresent();
    reloj.avanzar(Duration.ofMinutes(2));
    assertThat(jwt.validar(token)).isEmpty();
  }

  @Test
  @DisplayName("CP-FUN-04: un token revocado deja de ser válido; los demás siguen vigentes")
  void revoca() {
    String revocado = jwt.emitir(admin).token();
    String vigente = jwt.emitir(admin).token();

    jwt.revocar(revocado);

    assertThat(jwt.validar(revocado)).isEmpty();
    assertThat(jwt.validar(vigente)).isPresent();
  }

  @Test
  @DisplayName("escapa los caracteres especiales en las respuestas JSON de error")
  void escapaJson() {
    assertThat(RespuestaErrorSeguridad.escaparJson("/a\"b\\c<d>\n"))
        .isEqualTo("/a\\\"b\\\\c\\u003cd\\u003e\\u000a");
    assertThat(RespuestaErrorSeguridad.escaparJson(null)).isEmpty();
  }
}
