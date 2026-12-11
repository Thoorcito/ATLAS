package cl.duoc.atlas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import cl.duoc.atlas.exception.DatosInvalidosException;
import cl.duoc.atlas.exception.RecursoDuplicadoException;
import cl.duoc.atlas.exception.RecursoNoEncontradoException;
import cl.duoc.atlas.model.AccionAuditoria;
import cl.duoc.atlas.model.Cliente;
import cl.duoc.atlas.repository.ClienteRepository;
import java.util.List;
import java.util.Optional;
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

/** RF-4 y reglas RB-1, RB-2 y RB-4 de clientes. */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ClienteServiceImplTest {

  @Mock private ClienteRepository clienteRepository;
  @Mock private AuditoriaService auditoriaService;

  private ClienteServiceImpl servicio;

  @BeforeEach
  void preparar() {
    servicio = new ClienteServiceImpl(clienteRepository, auditoriaService);
    when(clienteRepository.save(any(Cliente.class)))
        .thenAnswer(
            inv -> {
              Cliente c = inv.getArgument(0);
              if (c.getId() == null) {
                c.setId(10L);
              }
              return c;
            });
  }

  private static Cliente cliente(String rut) {
    return new Cliente(rut, "Ferretería", "desc", "Av. 1", "a@a.cl", "+56911111111");
  }

  private static Cliente guardado(Long id, String rut, boolean activo) {
    Cliente c = cliente(rut);
    c.setId(id);
    c.setActivo(activo);
    return c;
  }

  @Test
  @DisplayName("CP-FUN-09: lista activos con filtro recortado, ordenados por nombre")
  void listar() {
    Page<Cliente> pagina = new PageImpl<>(List.of(guardado(1L, "12345678-5", true)));
    when(clienteRepository.findByActivoTrueAndNombreContainingIgnoreCase(anyString(), any()))
        .thenReturn(pagina);
    ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);

    assertThat(servicio.listar("  espiga ", 2, 5)).isSameAs(pagina);

    verify(clienteRepository)
        .findByActivoTrueAndNombreContainingIgnoreCase(eq("espiga"), captor.capture());
    assertThat(captor.getValue().getPageNumber()).isEqualTo(2);
    assertThat(captor.getValue().getPageSize()).isEqualTo(5);
    assertThat(captor.getValue().getSort()).isEqualTo(Sort.by("nombre"));
  }

  @Test
  @DisplayName("un filtro nulo se trata como vacío")
  void listarSinFiltro() {
    servicio.listar(null, 0, 10);
    verify(clienteRepository).findByActivoTrueAndNombreContainingIgnoreCase(eq(""), any());
  }

  @Test
  @DisplayName("CP-FUN-09: página y tamaño fuera de rango responden 400")
  void listarFueraDeRango() {
    assertThatThrownBy(() -> servicio.listar("", -1, 10))
        .isInstanceOf(DatosInvalidosException.class);
    assertThatThrownBy(() -> servicio.listar("", 0, 0)).isInstanceOf(DatosInvalidosException.class);
    assertThatThrownBy(() -> servicio.listar("", 0, 51))
        .isInstanceOf(DatosInvalidosException.class)
        .hasMessageContaining("entre 1 y 50");
    servicio.listar("", 0, 50);
    servicio.listar("", 0, 1);
  }

  @Test
  @DisplayName("obtener devuelve solo clientes activos")
  void obtener() {
    when(clienteRepository.findById(1L)).thenReturn(Optional.of(guardado(1L, "1", true)));
    when(clienteRepository.findById(2L)).thenReturn(Optional.of(guardado(2L, "2", false)));

    assertThat(servicio.obtener(1L).getId()).isEqualTo(1L);
    assertThatThrownBy(() -> servicio.obtener(2L))
        .isInstanceOf(RecursoNoEncontradoException.class)
        .hasMessageContaining("cliente con id 2");
    assertThatThrownBy(() -> servicio.obtener(3L)).isInstanceOf(RecursoNoEncontradoException.class);
  }

  @Test
  @DisplayName("CP-FUN-06: crea el cliente con RUT normalizado, activo y auditado")
  void crear() {
    Cliente nuevo = cliente("12.345.678-5");
    nuevo.setId(99L);
    nuevo.setActivo(false);

    Cliente creado = servicio.crear(nuevo, "admin");

    assertThat(creado.getId()).isEqualTo(10L);
    assertThat(creado.getRut()).isEqualTo("12345678-5");
    assertThat(creado.isActivo()).isTrue();
    verify(auditoriaService).registrar(AccionAuditoria.CREAR_CLIENTE, "admin", "cliente", 10L);
  }

  @Test
  @DisplayName("CP-FUN-08 / RB-1: un RUT con dígito verificador incorrecto se rechaza")
  void crearRutInvalido() {
    assertThatThrownBy(() -> servicio.crear(cliente("12.345.678-9"), "admin"))
        .isInstanceOf(DatosInvalidosException.class)
        .hasMessageContaining("dígito verificador incorrecto");
    verify(clienteRepository, never()).save(any());
    verifyNoInteractions(auditoriaService);
  }

  @Test
  @DisplayName("CP-FUN-07 / RB-2: un RUT repetido responde 409")
  void crearDuplicado() {
    when(clienteRepository.findByRut("12345678-5"))
        .thenReturn(Optional.of(guardado(5L, "12345678-5", true)));

    assertThatThrownBy(() -> servicio.crear(cliente("12345678-5"), "admin"))
        .isInstanceOf(RecursoDuplicadoException.class)
        .hasMessageContaining("12345678-5");
    verify(clienteRepository, never()).save(any());
  }

  @Test
  @DisplayName("CP-FUN-10: actualiza los datos y audita la edición")
  void actualizar() {
    when(clienteRepository.findById(1L)).thenReturn(Optional.of(guardado(1L, "12345678-5", true)));
    when(clienteRepository.findByRut("11111111-1")).thenReturn(Optional.empty());
    Cliente cambios = new Cliente("11.111.111-1", "Nuevo", "x", "Calle 2", "b@b.cl", "+5622222222");

    Cliente actualizado = servicio.actualizar(1L, cambios, "admin");

    assertThat(actualizado.getRut()).isEqualTo("11111111-1");
    assertThat(actualizado.getNombre()).isEqualTo("Nuevo");
    verify(auditoriaService).registrar(AccionAuditoria.EDITAR_CLIENTE, "admin", "cliente", 1L);
  }

  @Test
  @DisplayName("actualizar conservando su propio RUT está permitido")
  void actualizarMismoRut() {
    Cliente actual = guardado(1L, "12345678-5", true);
    when(clienteRepository.findById(1L)).thenReturn(Optional.of(actual));
    when(clienteRepository.findByRut("12345678-5")).thenReturn(Optional.of(actual));

    servicio.actualizar(1L, cliente("12345678-5"), "admin");

    verify(clienteRepository).save(actual);
  }

  @Test
  @DisplayName("RB-2: no se puede actualizar con el RUT de otro cliente")
  void actualizarRutDeOtro() {
    when(clienteRepository.findById(1L)).thenReturn(Optional.of(guardado(1L, "12345678-5", true)));
    when(clienteRepository.findByRut("11111111-1"))
        .thenReturn(Optional.of(guardado(2L, "11111111-1", true)));

    assertThatThrownBy(() -> servicio.actualizar(1L, cliente("11111111-1"), "admin"))
        .isInstanceOf(RecursoDuplicadoException.class);
    verify(clienteRepository, never()).save(any());
  }

  @Test
  @DisplayName("CP-FUN-01 / RB-4: eliminar sin confirmación responde 400 y no toca datos")
  void eliminarSinConfirmar() {
    assertThatThrownBy(() -> servicio.eliminar(1L, false, "admin"))
        .isInstanceOf(DatosInvalidosException.class)
        .hasMessageContaining("confirmar=true");
    verifyNoInteractions(clienteRepository, auditoriaService);
  }

  @Test
  @DisplayName("CP-FUN-01 / RB-4: la eliminación confirmada es lógica y queda auditada")
  void eliminarConfirmado() {
    Cliente actual = guardado(1L, "12345678-5", true);
    when(clienteRepository.findById(1L)).thenReturn(Optional.of(actual));

    servicio.eliminar(1L, true, "admin");

    assertThat(actual.isActivo()).isFalse();
    verify(clienteRepository).save(actual);
    verify(clienteRepository, never()).delete(any());
    verify(auditoriaService).registrar(AccionAuditoria.ELIMINAR_CLIENTE, "admin", "cliente", 1L);
  }
}
