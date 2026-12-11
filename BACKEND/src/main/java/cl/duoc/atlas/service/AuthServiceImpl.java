package cl.duoc.atlas.service;

import cl.duoc.atlas.exception.CredencialesInvalidasException;
import cl.duoc.atlas.exception.CuentaBloqueadaException;
import cl.duoc.atlas.model.AccionAuditoria;
import cl.duoc.atlas.model.Sesion;
import cl.duoc.atlas.model.Usuario;
import cl.duoc.atlas.repository.UsuarioRepository;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Autenticación (RF-1).
 *
 * <ul>
 *   <li>Contraseña verificada con bcrypt (NFR-SEG-2). Si el usuario no existe se compara contra un
 *       hash ficticio para que el tiempo de respuesta no revele qué usuarios existen.
 *   <li>Emisión del JWT (NFR-SEG-9) y revocación en el logout.
 *   <li>Bloqueo temporal tras {@value #MAX_INTENTOS} intentos fallidos (fuerza bruta, A07).
 *   <li>Un usuario desactivado (RF-3) no puede iniciar sesión.
 * </ul>
 */
@Service
public class AuthServiceImpl implements AuthService {

  /** Intentos fallidos permitidos antes del bloqueo. */
  public static final int MAX_INTENTOS = 5;

  /** Duración del bloqueo. */
  public static final Duration BLOQUEO = Duration.ofMinutes(15);

  private final UsuarioRepository usuarioRepository;
  private final PasswordEncoder passwordEncoder;
  private final TokenService tokenService;
  private final AuditoriaService auditoriaService;
  private final Clock clock;
  private final Map<String, Intentos> intentos = new ConcurrentHashMap<>();
  private final String hashFicticio;

  public AuthServiceImpl(
      UsuarioRepository usuarioRepository,
      PasswordEncoder passwordEncoder,
      TokenService tokenService,
      AuditoriaService auditoriaService,
      Clock clock) {
    this.usuarioRepository = usuarioRepository;
    this.passwordEncoder = passwordEncoder;
    this.tokenService = tokenService;
    this.auditoriaService = auditoriaService;
    this.clock = clock;
    this.hashFicticio = passwordEncoder.encode("usuario-inexistente");
  }

  @Override
  public Sesion login(String nombreUsuario, String contrasena) {
    String clave = nombreUsuario.trim().toLowerCase(Locale.ROOT);
    Instant ahora = clock.instant();
    Intentos previos = intentos.get(clave);
    if (previos != null && previos.estaBloqueado(ahora)) {
      auditoriaService.registrar(AccionAuditoria.LOGIN_BLOQUEADO, clave, null, null);
      throw new CuentaBloqueadaException(BLOQUEO.toMinutes());
    }
    Optional<Usuario> usuario =
        usuarioRepository.findByNombreUsuario(clave).filter(Usuario::isActivo);
    String hash = usuario.map(Usuario::getHashContrasena).orElse(hashFicticio);
    boolean coincide = passwordEncoder.matches(contrasena, hash);
    if (usuario.isEmpty() || !coincide) {
      registrarFallo(clave, ahora);
      auditoriaService.registrar(AccionAuditoria.LOGIN_FALLIDO, clave, null, null);
      throw new CredencialesInvalidasException();
    }
    intentos.remove(clave);
    auditoriaService.registrar(
        AccionAuditoria.LOGIN_EXITOSO, clave, "usuario", usuario.get().getId());
    return tokenService.emitir(usuario.get());
  }

  @Override
  public void logout(String token, String nombreUsuario) {
    tokenService.revocar(token);
    auditoriaService.registrar(AccionAuditoria.LOGOUT, nombreUsuario, null, null);
  }

  private void registrarFallo(String clave, Instant ahora) {
    intentos.compute(
        clave,
        (k, previo) -> {
          int fallidos = previo == null || previo.bloqueoVencido(ahora) ? 1 : previo.fallidos() + 1;
          Instant hasta = fallidos >= MAX_INTENTOS ? ahora.plus(BLOQUEO) : null;
          return new Intentos(fallidos, hasta);
        });
  }

  /** Intentos fallidos de un usuario y, si corresponde, hasta cuándo está bloqueado. */
  private record Intentos(int fallidos, Instant bloqueadoHasta) {

    boolean estaBloqueado(Instant ahora) {
      return bloqueadoHasta != null && ahora.isBefore(bloqueadoHasta);
    }

    boolean bloqueoVencido(Instant ahora) {
      return bloqueadoHasta != null && !ahora.isBefore(bloqueadoHasta);
    }
  }
}
