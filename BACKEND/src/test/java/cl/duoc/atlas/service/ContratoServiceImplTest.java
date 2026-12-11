package cl.duoc.atlas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cl.duoc.atlas.exception.DatosInvalidosException;
import cl.duoc.atlas.exception.RecursoNoEncontradoException;
import cl.duoc.atlas.model.AccionAuditoria;
import cl.duoc.atlas.model.Cliente;
import cl.duoc.atlas.model.Contrato;
import cl.duoc.atlas.model.EstadoContrato;
import cl.duoc.atlas.repository.ClienteRepository;
import cl.duoc.atlas.repository.ContratoRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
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

/** RF-5 y reglas RB-3, RB-5 y RB-6 de contratos. */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ContratoServiceImplTest {

  private static final LocalDate HOY = LocalDate.of(2026, 12, 10);

  @Mock private ContratoRepository contratoRepository;
  @Mock private ClienteRepository clienteRepository;
  @Mock private AuditoriaService auditoriaService;

  private ContratoServiceImpl servicio;

  @BeforeEach
  void preparar() {
    RelojAjustable reloj = new RelojAjustable(Instant.parse("2026-12-10T15:00:00Z"));
    servicio =
        new ContratoServiceImpl(contratoRepository, clienteRepository, auditoriaService, reloj);
    when(contratoRepository.save(any(Contrato.class)))
        .thenAnswer(
            inv -> {
              Contrato c = inv.getArgument(0);
              if (c.getId() == null) {
                c.setId(20L);
              }
              return c;
            });
    Cliente activo = new Cliente("12345678-5", "A", null, "Dir", "a@a.cl", "12345678");
    activo.setId(1L);
    Cliente inactivo = new Cliente("11111111-1", "B", null, "Dir", "b@b.cl", "12345678");
    inactivo.setId(2L);
    inactivo.setActivo(false);
    when(clienteRepository.findById(1L)).thenReturn(Optional.of(activo));
    when(clienteRepository.findById(2L)).thenReturn(Optional.of(inactivo));
  }

  private static Contrato contrato(LocalDate inicio, LocalDate termino, String monto) {
    return new Contrato("Suministro", "desc", inicio, termino, new BigDecimal(monto));
  }

  private Contrato existente() {
    Contrato c = contrato(HOY, HOY.plusDays(100), "1000");
    c.setId(5L);
    c.setClienteId(1L);
    when(contratoRepository.findById(5L)).thenReturn(Optional.of(c));
    return c;
  }

  @Test
  @DisplayName("lista los contratos de un cliente activo")
  void listar() {
    List<Contrato> lista = List.of(contrato(HOY, HOY, "1"));
    when(contratoRepository.findByClienteIdOrderByFechaTerminoAsc(1L)).thenReturn(lista);

    assertThat(servicio.listarPorCliente(1L)).isSameAs(lista);
  }

  @Test
  @DisplayName("CP-FUN-01: los contratos de un cliente eliminado no se muestran (404)")
  void listarClienteInactivo() {
    assertThatThrownBy(() -> servicio.listarPorCliente(2L))
        .isInstanceOf(RecursoNoEncontradoException.class);
    assertThatThrownBy(() -> servicio.listarPorCliente(9L))
        .isInstanceOf(RecursoNoEncontradoException.class)
        .hasMessageContaining("cliente con id 9");
  }

  @Test
  @DisplayName("CP-FUN-11: crea el contrato asociado al cliente y lo audita")
  void crear() {
    Contrato nuevo = contrato(HOY, HOY.plusDays(200), "1500000");
    nuevo.setId(77L);

    Contrato creado = servicio.crear(1L, nuevo, "admin");

    assertThat(creado.getId()).isEqualTo(20L);
    assertThat(creado.getClienteId()).isEqualTo(1L);
    verify(auditoriaService).registrar(AccionAuditoria.CREAR_CONTRATO, "admin", "contrato", 20L);
  }

  @Test
  @DisplayName("CP-FUN-12 / RB-5: fecha de término anterior al inicio responde 400")
  void crearFechasInvalidas() {
    assertThatThrownBy(() -> servicio.crear(1L, contrato(HOY, HOY.minusDays(1), "10"), "admin"))
        .isInstanceOf(DatosInvalidosException.class)
        .hasMessageContaining("fecha de término");
    verify(contratoRepository, never()).save(any());
  }

  @Test
  @DisplayName("CP-FUN-13 / RB-6: un monto cero o negativo responde 400")
  void crearMontoInvalido() {
    assertThatThrownBy(() -> servicio.crear(1L, contrato(HOY, HOY, "0"), "admin"))
        .isInstanceOf(DatosInvalidosException.class)
        .hasMessageContaining("mayor que cero");
    assertThatThrownBy(() -> servicio.crear(1L, contrato(HOY, HOY, "-5"), "admin"))
        .isInstanceOf(DatosInvalidosException.class);
    verify(contratoRepository, never()).save(any());
  }

  @Test
  @DisplayName("no se crean contratos para clientes eliminados")
  void crearClienteInactivo() {
    assertThatThrownBy(() -> servicio.crear(2L, contrato(HOY, HOY, "1"), "admin"))
        .isInstanceOf(RecursoNoEncontradoException.class);
  }

  @Test
  @DisplayName("actualiza los datos editables y audita")
  void actualizar() {
    Contrato actual = existente();

    Contrato resultado = servicio.actualizar(5L, contrato(HOY, HOY.plusDays(5), "999"), "admin");

    assertThat(resultado.getFechaTermino()).isEqualTo(HOY.plusDays(5));
    assertThat(resultado.getMonto()).isEqualByComparingTo("999");
    assertThat(resultado.getClienteId()).isEqualTo(1L);
    verify(contratoRepository).save(actual);
    verify(auditoriaService).registrar(AccionAuditoria.EDITAR_CONTRATO, "admin", "contrato", 5L);
  }

  @Test
  @DisplayName("actualizar con datos inválidos no guarda")
  void actualizarInvalido() {
    existente();
    assertThatThrownBy(() -> servicio.actualizar(5L, contrato(HOY, HOY.minusDays(3), "1"), "a"))
        .isInstanceOf(DatosInvalidosException.class);
    verify(contratoRepository, never()).save(any());
  }

  @Test
  @DisplayName("obtener un contrato inexistente responde 404")
  void obtenerInexistente() {
    assertThatThrownBy(() -> servicio.obtener(404L))
        .isInstanceOf(RecursoNoEncontradoException.class)
        .hasMessageContaining("contrato con id 404");
  }

  @Test
  @DisplayName("elimina el contrato y audita")
  void eliminar() {
    Contrato actual = existente();

    servicio.eliminar(5L, "admin");

    verify(contratoRepository).delete(actual);
    verify(auditoriaService).registrar(AccionAuditoria.ELIMINAR_CONTRATO, "admin", "contrato", 5L);
  }

  @Test
  @DisplayName("CP-FUN-02 / RB-3: el estado se calcula con la fecha del reloj (zona de Chile)")
  void estado() {
    assertThat(servicio.estado(contrato(HOY, HOY.plusDays(31), "1")))
        .isEqualTo(EstadoContrato.ACTIVO);
    assertThat(servicio.estado(contrato(HOY, HOY.plusDays(30), "1")))
        .isEqualTo(EstadoContrato.POR_VENCER);
    assertThat(servicio.estado(contrato(HOY.minusDays(9), HOY.minusDays(1), "1")))
        .isEqualTo(EstadoContrato.EXPIRADO);
  }
}
