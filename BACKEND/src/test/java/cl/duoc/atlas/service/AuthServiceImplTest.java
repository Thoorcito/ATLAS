package cl.duoc.atlas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cl.duoc.atlas.exception.CredencialesInvalidasException;
import cl.duoc.atlas.exception.CuentaBloqueadaException;
import cl.duoc.atlas.model.AccionAuditoria;
import cl.duoc.atlas.model.Rol;
import cl.duoc.atlas.model.Sesion;
import cl.duoc.atlas.model.Usuario;
import cl.duoc.atlas.repository.UsuarioRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.crypto.password.PasswordEncoder;

/** RF-1: inicio de sesión, bloqueo por fuerza bruta (CP-SEG-03) y cierre de sesión. */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AuthServiceImplTest {

  private static final String HASH = "$2a$12$hash-real";
  private static final String HASH_FICTICIO = "$2a$12$hash-ficticio";

  @Mock private UsuarioRepository usuarioRepository;
  @Mock private PasswordEncoder passwordEncoder;
  @Mock private TokenService tokenService;
  @Mock private AuditoriaService auditoriaService;

  private RelojAjustable reloj;
  private AuthServiceImpl servicio;
  private Usuario admin;

  @BeforeEach
  void preparar() {
    reloj = new RelojAjustable(Instant.parse("2026-12-10T15:00:00Z"));
    when(passwordEncoder.encode("usuario-inexistente")).thenReturn(HASH_FICTICIO);
    servicio =
        new AuthServiceImpl(
            usuarioRepository, passwordEncoder, tokenService, auditoriaService, reloj);
    admin = new Usuario("admin", "Administrador", HASH, Rol.ADMIN, reloj.instant());
    admin.setId(1L);
  }

  private void fallar(String usuario, int veces) {
    for (int i = 0; i < veces; i++) {
      String clave = "Incorrecta#" + i;
      assertThatThrownBy(() -> servicio.login(usuario, clave))
          .isInstanceOf(CredencialesInvalidasException.class);
    }
  }

  @Test
  @DisplayName("CP-FUN-03: credenciales correctas entregan la sesión y se auditan")
  void loginCorrecto() {
    Sesion esperada = new Sesion("jwt", reloj.instant(), "admin", Rol.ADMIN);
    when(usuarioRepository.findByNombreUsuario("admin")).thenReturn(Optional.of(admin));
    when(passwordEncoder.matches("Admin#Atlas2026", HASH)).thenReturn(true);
    when(tokenService.emitir(admin)).thenReturn(esperada);

    Sesion sesion = servicio.login("  Admin ", "Admin#Atlas2026");

    assertThat(sesion).isSameAs(esperada);
    verify(auditoriaService).registrar(AccionAuditoria.LOGIN_EXITOSO, "admin", "usuario", 1L);
  }

  @Test
  @DisplayName("CP-SEG-02: contraseña incorrecta responde con un error genérico y se audita")
  void contrasenaIncorrecta() {
    when(usuarioRepository.findByNombreUsuario("admin")).thenReturn(Optional.of(admin));

    assertThatThrownBy(() -> servicio.login("admin", "Mala#Clave1234"))
        .isInstanceOf(CredencialesInvalidasException.class)
        .hasMessage("Usuario o contraseña incorrectos");
    verify(auditoriaService).registrar(AccionAuditoria.LOGIN_FALLIDO, "admin", null, null);
    verify(tokenService, never()).emitir(any());
  }

  @Test
  @DisplayName("CP-SEG-02: un usuario inexistente se compara contra un hash ficticio")
  void usuarioInexistenteUsaHashFicticio() {
    assertThatThrownBy(() -> servicio.login("nadie", "Clave#1234567"))
        .isInstanceOf(CredencialesInvalidasException.class);
    verify(passwordEncoder).matches("Clave#1234567", HASH_FICTICIO);
  }

  @Test
  @DisplayName("RF-3: un usuario desactivado no inicia sesión aunque la contraseña coincida")
  void usuarioDesactivado() {
    admin.setActivo(false);
    when(usuarioRepository.findByNombreUsuario("admin")).thenReturn(Optional.of(admin));
    when(passwordEncoder.matches("Admin#Atlas2026", HASH_FICTICIO)).thenReturn(true);

    assertThatThrownBy(() -> servicio.login("admin", "Admin#Atlas2026"))
        .isInstanceOf(CredencialesInvalidasException.class);
    verify(tokenService, never()).emitir(any());
  }

  @Test
  @DisplayName("CP-SEG-03: el quinto intento fallido bloquea la cuenta y el sexto responde 429")
  void bloqueoTrasCincoIntentos() {
    fallar("intruso", 5);

    assertThatThrownBy(() -> servicio.login("intruso", "Otra#Clave1234"))
        .isInstanceOf(CuentaBloqueadaException.class)
        .hasMessageContaining("Demasiados intentos fallidos")
        .hasMessageContaining("15 minutos");
    verify(auditoriaService).registrar(AccionAuditoria.LOGIN_BLOQUEADO, "intruso", null, null);
  }

  @Test
  @DisplayName("CP-SEG-03: cuatro intentos fallidos todavía no bloquean")
  void cuatroIntentosNoBloquean() {
    fallar("intruso", 4);

    assertThatThrownBy(() -> servicio.login("intruso", "Otra#Clave1234"))
        .isInstanceOf(CredencialesInvalidasException.class);
  }

  @Test
  @DisplayName("el bloqueo dura exactamente 15 minutos")
  void bloqueoVence() {
    when(usuarioRepository.findByNombreUsuario("admin")).thenReturn(Optional.of(admin));
    when(passwordEncoder.matches("Admin#Atlas2026", HASH)).thenReturn(true);
    fallar("admin", 5);

    reloj.avanzar(Duration.ofMinutes(15).minusSeconds(1));
    assertThatThrownBy(() -> servicio.login("admin", "Admin#Atlas2026"))
        .isInstanceOf(CuentaBloqueadaException.class);

    reloj.avanzar(Duration.ofSeconds(1));
    servicio.login("admin", "Admin#Atlas2026");
    verify(tokenService).emitir(admin);
  }

  @Test
  @DisplayName("tras vencer el bloqueo el contador vuelve a empezar")
  void contadorReiniciaTrasBloqueo() {
    fallar("intruso", 5);
    reloj.avanzar(AuthServiceImpl.BLOQUEO);

    fallar("intruso", 1);
    assertThatThrownBy(() -> servicio.login("intruso", "Otra#Clave1234"))
        .isInstanceOf(CredencialesInvalidasException.class);
  }

  @Test
  @DisplayName("un inicio de sesión correcto reinicia el contador de intentos")
  void loginCorrectoReiniciaContador() {
    when(usuarioRepository.findByNombreUsuario("admin")).thenReturn(Optional.of(admin));
    when(passwordEncoder.matches("Admin#Atlas2026", HASH)).thenReturn(true);

    fallar("admin", 4);
    servicio.login("admin", "Admin#Atlas2026");
    fallar("admin", 4);

    assertThatThrownBy(() -> servicio.login("admin", "Mala#Clave1234"))
        .isInstanceOf(CredencialesInvalidasException.class);
  }

  @Test
  @DisplayName("CP-FUN-04: el logout revoca el token y queda auditado")
  void logout() {
    servicio.logout("token-actual", "admin");

    verify(tokenService).revocar("token-actual");
    verify(auditoriaService).registrar(AccionAuditoria.LOGOUT, "admin", null, null);
  }
}
