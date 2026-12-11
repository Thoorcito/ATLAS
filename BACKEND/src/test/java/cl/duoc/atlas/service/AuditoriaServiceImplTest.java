package cl.duoc.atlas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cl.duoc.atlas.exception.DatosInvalidosException;
import cl.duoc.atlas.model.AccionAuditoria;
import cl.duoc.atlas.model.RegistroAuditoria;
import cl.duoc.atlas.repository.AuditoriaRepository;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/** RF-6: registro de auditoría sin datos personales y resistente a inyección en el log. */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AuditoriaServiceImplTest {

  private static final Instant AHORA = Instant.parse("2026-12-10T15:00:00Z");

  @Mock private AuditoriaRepository auditoriaRepository;

  private AuditoriaServiceImpl servicio;

  @BeforeEach
  void preparar() {
    servicio = new AuditoriaServiceImpl(auditoriaRepository, new RelojAjustable(AHORA));
  }

  private RegistroAuditoria registrado() {
    ArgumentCaptor<RegistroAuditoria> captor = ArgumentCaptor.forClass(RegistroAuditoria.class);
    verify(auditoriaRepository).save(captor.capture());
    return captor.getValue();
  }

  @Test
  @DisplayName("CP-FUN-19: guarda quién, qué, sobre qué recurso y cuándo")
  void registra() {
    servicio.registrar(AccionAuditoria.CREAR_CLIENTE, "admin", "cliente", 7L);

    RegistroAuditoria r = registrado();
    assertThat(r.getFecha()).isEqualTo(AHORA);
    assertThat(r.getUsuario()).isEqualTo("admin");
    assertThat(r.getAccion()).isEqualTo(AccionAuditoria.CREAR_CLIENTE);
    assertThat(r.getRecurso()).isEqualTo("cliente");
    assertThat(r.getRecursoId()).isEqualTo(7L);
  }

  @Test
  @DisplayName("CWE-117: los saltos de línea del usuario se neutralizan")
  void neutralizaSaltosDeLinea() {
    servicio.registrar(AccionAuditoria.LOGIN_FALLIDO, "x\naccion=LOGIN_EXITOSO\r\t", null, null);

    assertThat(registrado().getUsuario()).isEqualTo("x_accion=LOGIN_EXITOSO__");
  }

  @Test
  @DisplayName("el usuario se recorta a 50 caracteres y uno vacío se registra como anónimo")
  void recortaYAnonimo() {
    assertThat(AuditoriaServiceImpl.sanitizar("a".repeat(51))).hasSize(50);
    assertThat(AuditoriaServiceImpl.sanitizar("a".repeat(50))).hasSize(50);
    assertThat(AuditoriaServiceImpl.sanitizar(null)).isEqualTo("anonimo");
    assertThat(AuditoriaServiceImpl.sanitizar("  ")).isEqualTo("anonimo");
  }

  @Test
  @DisplayName("lista todo, del más reciente al más antiguo, si no hay filtro")
  void listarTodo() {
    Page<RegistroAuditoria> pagina = new PageImpl<>(List.of());
    when(auditoriaRepository.findAll(any(Pageable.class))).thenReturn(pagina);
    ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);

    assertThat(servicio.listar(null, 1, 20)).isSameAs(pagina);

    verify(auditoriaRepository).findAll(captor.capture());
    assertThat(captor.getValue().getPageNumber()).isEqualTo(1);
    assertThat(captor.getValue().getPageSize()).isEqualTo(20);
    assertThat(captor.getValue().getSort().getOrderFor("fecha").getDirection())
        .isEqualTo(Sort.Direction.DESC);
    verify(auditoriaRepository, never()).findByAccion(any(), any());
  }

  @Test
  @DisplayName("CP-FUN-20: filtra por acción")
  void listarPorAccion() {
    Page<RegistroAuditoria> pagina = new PageImpl<>(List.of());
    when(auditoriaRepository.findByAccion(eq(AccionAuditoria.LOGIN_FALLIDO), any()))
        .thenReturn(pagina);

    assertThat(servicio.listar(AccionAuditoria.LOGIN_FALLIDO, 0, 10)).isSameAs(pagina);
    verify(auditoriaRepository, never()).findAll(any(Pageable.class));
  }

  @Test
  @DisplayName("valida el rango de paginación (máximo 100)")
  void validaRango() {
    assertThatThrownBy(() -> servicio.listar(null, 0, 101))
        .isInstanceOf(DatosInvalidosException.class)
        .hasMessageContaining("entre 1 y 100");
    assertThatThrownBy(() -> servicio.listar(null, -1, 10))
        .isInstanceOf(DatosInvalidosException.class);
    when(auditoriaRepository.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(List.of()));
    servicio.listar(null, 0, 100);
  }
}
