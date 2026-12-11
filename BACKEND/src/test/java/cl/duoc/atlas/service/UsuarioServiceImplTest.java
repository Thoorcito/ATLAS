package cl.duoc.atlas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cl.duoc.atlas.exception.DatosInvalidosException;
import cl.duoc.atlas.exception.RecursoDuplicadoException;
import cl.duoc.atlas.exception.RecursoNoEncontradoException;
import cl.duoc.atlas.model.AccionAuditoria;
import cl.duoc.atlas.model.Rol;
import cl.duoc.atlas.model.Usuario;
import cl.duoc.atlas.repository.UsuarioRepository;
import java.time.Instant;
import java.util.List;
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

/** RF-2 (registro con política de contraseñas) y RF-3 (activar y desactivar usuarios). */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class UsuarioServiceImplTest {

  private static final Instant AHORA = Instant.parse("2026-12-10T15:00:00Z");
  private static final String CLAVE = "Clave#Segura2027";

  @Mock private UsuarioRepository usuarioRepository;
  @Mock private PasswordEncoder passwordEncoder;
  @Mock private AuditoriaService auditoriaService;

  private UsuarioServiceImpl servicio;

  @BeforeEach
  void preparar() {
    servicio =
        new UsuarioServiceImpl(
            usuarioRepository, passwordEncoder, auditoriaService, new RelojAjustable(AHORA));
    when(passwordEncoder.encode(CLAVE)).thenReturn("$2a$12$hash");
    when(usuarioRepository.save(any(Usuario.class)))
        .thenAnswer(
            inv -> {
              Usuario u = inv.getArgument(0);
              if (u.getId() == null) {
                u.setId(30L);
              }
              return u;
            });
  }

  private Usuario existente(Long id, String nombre) {
    Usuario u = new Usuario(nombre, "Nombre", "$h", Rol.EDITOR, AHORA);
    u.setId(id);
    when(usuarioRepository.findById(id)).thenReturn(Optional.of(u));
    return u;
  }

  @Test
  @DisplayName("CP-FUN-14: registra el usuario con nombre normalizado y contraseña cifrada")
  void registrar() {
    Usuario creado = servicio.registrar("  MPerez ", " María Pérez ", CLAVE, Rol.EDITOR, "admin");

    assertThat(creado.getId()).isEqualTo(30L);
    assertThat(creado.getNombreUsuario()).isEqualTo("mperez");
    assertThat(creado.getNombreCompleto()).isEqualTo("María Pérez");
    assertThat(creado.getHashContrasena()).isEqualTo("$2a$12$hash");
    assertThat(creado.getRol()).isEqualTo(Rol.EDITOR);
    assertThat(creado.isActivo()).isTrue();
    assertThat(creado.getCreadoEn()).isEqualTo(AHORA);
    verify(auditoriaService).registrar(AccionAuditoria.CREAR_USUARIO, "admin", "usuario", 30L);
  }

  @Test
  @DisplayName("rechaza nombres de usuario con formato inválido")
  void nombreInvalido() {
    assertThatThrownBy(() -> servicio.registrar("ab", "Nombre", CLAVE, Rol.EDITOR, "admin"))
        .isInstanceOf(DatosInvalidosException.class)
        .hasMessageContaining("entre 3 y 30");
    assertThatThrownBy(() -> servicio.registrar(null, "Nombre", CLAVE, Rol.EDITOR, "admin"))
        .isInstanceOf(DatosInvalidosException.class);
    assertThatThrownBy(() -> servicio.registrar("con espacio", "N", CLAVE, Rol.EDITOR, "admin"))
        .isInstanceOf(DatosInvalidosException.class);
    verify(usuarioRepository, never()).save(any());
  }

  @Test
  @DisplayName("CP-FUN-16: un nombre de usuario repetido responde 409")
  void duplicado() {
    when(usuarioRepository.existsByNombreUsuario("mperez")).thenReturn(true);

    assertThatThrownBy(() -> servicio.registrar("mperez", "María", CLAVE, Rol.EDITOR, "admin"))
        .isInstanceOf(RecursoDuplicadoException.class)
        .hasMessageContaining("mperez");
    verify(usuarioRepository, never()).save(any());
  }

  @Test
  @DisplayName("CP-FUN-15: una contraseña débil se rechaza indicando qué le falta")
  void contrasenaDebil() {
    assertThatThrownBy(() -> servicio.registrar("mperez", "María", "corta1", Rol.EDITOR, "admin"))
        .isInstanceOf(DatosInvalidosException.class)
        .hasMessageContaining("no cumple la política")
        .hasMessageContaining("al menos una mayúscula")
        .hasMessageContaining("entre 12 y 72 caracteres");
    verify(passwordEncoder, never()).encode("corta1");
    verify(usuarioRepository, never()).save(any());
  }

  @Test
  @DisplayName("lista los usuarios ordenados")
  void listar() {
    List<Usuario> lista = List.of(new Usuario("a", "A", "$h", Rol.ADMIN, AHORA));
    when(usuarioRepository.findAllByOrderByNombreUsuarioAsc()).thenReturn(lista);

    assertThat(servicio.listar()).isSameAs(lista);
  }

  @Test
  @DisplayName("CP-FUN-17: desactiva a otro usuario y lo audita")
  void desactivar() {
    Usuario otro = existente(4L, "mperez");

    Usuario resultado = servicio.cambiarEstado(4L, false, "admin");

    assertThat(resultado.isActivo()).isFalse();
    verify(usuarioRepository).save(otro);
    verify(auditoriaService).registrar(AccionAuditoria.DESACTIVAR_USUARIO, "admin", "usuario", 4L);
  }

  @Test
  @DisplayName("reactiva un usuario y lo audita")
  void activar() {
    Usuario otro = existente(4L, "mperez");
    otro.setActivo(false);

    assertThat(servicio.cambiarEstado(4L, true, "admin").isActivo()).isTrue();
    verify(auditoriaService).registrar(AccionAuditoria.ACTIVAR_USUARIO, "admin", "usuario", 4L);
  }

  @Test
  @DisplayName("CP-FUN-18: un administrador no puede desactivar su propia cuenta")
  void noSeDesactivaASiMismo() {
    existente(1L, "admin");

    assertThatThrownBy(() -> servicio.cambiarEstado(1L, false, "admin"))
        .isInstanceOf(DatosInvalidosException.class)
        .hasMessageContaining("propia cuenta");
    verify(usuarioRepository, never()).save(any());
  }

  @Test
  @DisplayName("activar la propia cuenta sí está permitido")
  void activarseASiMismo() {
    existente(1L, "admin");

    assertThat(servicio.cambiarEstado(1L, true, "admin").isActivo()).isTrue();
  }

  @Test
  @DisplayName("cambiar el estado de un usuario inexistente responde 404")
  void inexistente() {
    assertThatThrownBy(() -> servicio.cambiarEstado(99L, false, "admin"))
        .isInstanceOf(RecursoNoEncontradoException.class);
  }
}
