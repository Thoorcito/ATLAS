package cl.duoc.atlas.service;

import cl.duoc.atlas.exception.DatosInvalidosException;
import cl.duoc.atlas.exception.RecursoDuplicadoException;
import cl.duoc.atlas.exception.RecursoNoEncontradoException;
import cl.duoc.atlas.model.AccionAuditoria;
import cl.duoc.atlas.model.PoliticaContrasena;
import cl.duoc.atlas.model.Rol;
import cl.duoc.atlas.model.Usuario;
import cl.duoc.atlas.repository.UsuarioRepository;
import java.time.Clock;
import java.util.List;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/** Reglas de negocio de usuarios (RF-2, RF-3). */
@Service
public class UsuarioServiceImpl implements UsuarioService {

  /** Formato permitido para el nombre de usuario. */
  public static final String FORMATO_NOMBRE = "^[a-z0-9._-]{3,30}$";

  private static final String RECURSO = "usuario";

  private final UsuarioRepository usuarioRepository;
  private final PasswordEncoder passwordEncoder;
  private final AuditoriaService auditoriaService;
  private final Clock clock;

  public UsuarioServiceImpl(
      UsuarioRepository usuarioRepository,
      PasswordEncoder passwordEncoder,
      AuditoriaService auditoriaService,
      Clock clock) {
    this.usuarioRepository = usuarioRepository;
    this.passwordEncoder = passwordEncoder;
    this.auditoriaService = auditoriaService;
    this.clock = clock;
  }

  @Override
  public List<Usuario> listar() {
    return usuarioRepository.findAllByOrderByNombreUsuarioAsc();
  }

  @Override
  public Usuario registrar(
      String nombreUsuario, String nombreCompleto, String contrasena, Rol rol, String actor) {
    String nombre = nombreUsuario == null ? "" : nombreUsuario.trim().toLowerCase(Locale.ROOT);
    if (!nombre.matches(FORMATO_NOMBRE)) {
      throw new DatosInvalidosException(
          "El nombre de usuario debe tener entre 3 y 30 caracteres: letras minúsculas, números,"
              + " punto, guion o guion bajo");
    }
    if (usuarioRepository.existsByNombreUsuario(nombre)) {
      throw new RecursoDuplicadoException("Ya existe un usuario con el nombre " + nombre);
    }
    List<String> faltas = PoliticaContrasena.incumplimientos(contrasena, nombre);
    if (!faltas.isEmpty()) {
      throw new DatosInvalidosException(
          "La contraseña no cumple la política: debe tener " + String.join(", ", faltas));
    }
    Usuario nuevo =
        new Usuario(
            nombre,
            nombreCompleto.trim(),
            passwordEncoder.encode(contrasena),
            rol,
            clock.instant());
    Usuario creado = usuarioRepository.save(nuevo);
    auditoriaService.registrar(AccionAuditoria.CREAR_USUARIO, actor, RECURSO, creado.getId());
    return creado;
  }

  @Override
  public Usuario cambiarEstado(Long id, boolean activo, String actor) {
    Usuario usuario =
        usuarioRepository
            .findById(id)
            .orElseThrow(() -> new RecursoNoEncontradoException(RECURSO, id));
    if (!activo && usuario.getNombreUsuario().equals(actor)) {
      throw new DatosInvalidosException("No puede desactivar su propia cuenta");
    }
    usuario.setActivo(activo);
    Usuario guardado = usuarioRepository.save(usuario);
    AccionAuditoria accion =
        activo ? AccionAuditoria.ACTIVAR_USUARIO : AccionAuditoria.DESACTIVAR_USUARIO;
    auditoriaService.registrar(accion, actor, RECURSO, id);
    return guardado;
  }
}
