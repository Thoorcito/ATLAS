package cl.duoc.atlas.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** RB-5 (fechas coherentes), RB-6 (monto positivo) y edición de contratos y clientes. */
class ContratoTest {

  private static final LocalDate INICIO = LocalDate.of(2027, 1, 1);

  private static Contrato contrato(LocalDate inicio, LocalDate termino, String monto) {
    return new Contrato(
        "Título", "Desc", inicio, termino, monto == null ? null : new BigDecimal(monto));
  }

  @Test
  @DisplayName("RB-5: fechas válidas si el término es igual o posterior al inicio")
  void fechasValidas() {
    assertThat(contrato(INICIO, INICIO.plusDays(1), "1").tieneFechasValidas()).isTrue();
    assertThat(contrato(INICIO, INICIO, "1").tieneFechasValidas()).isTrue();
  }

  @Test
  @DisplayName("RB-5: fechas inválidas si el término es anterior o falta alguna")
  void fechasInvalidas() {
    assertThat(contrato(INICIO, INICIO.minusDays(1), "1").tieneFechasValidas()).isFalse();
    assertThat(contrato(null, INICIO, "1").tieneFechasValidas()).isFalse();
    assertThat(contrato(INICIO, null, "1").tieneFechasValidas()).isFalse();
  }

  @Test
  @DisplayName("RB-6: el monto debe ser mayor que cero")
  void montoValido() {
    assertThat(contrato(INICIO, INICIO, "0.01").tieneMontoValido()).isTrue();
    assertThat(contrato(INICIO, INICIO, "1500000").tieneMontoValido()).isTrue();
    assertThat(contrato(INICIO, INICIO, "0").tieneMontoValido()).isFalse();
    assertThat(contrato(INICIO, INICIO, "-1").tieneMontoValido()).isFalse();
    assertThat(contrato(INICIO, INICIO, null).tieneMontoValido()).isFalse();
  }

  @Test
  @DisplayName("el estado se delega en EstadoContrato con la fecha de término")
  void estado() {
    Contrato c = contrato(INICIO, INICIO.plusDays(10), "1");
    assertThat(c.estado(INICIO)).isEqualTo(EstadoContrato.POR_VENCER);
    assertThat(c.estado(INICIO.plusDays(11))).isEqualTo(EstadoContrato.EXPIRADO);
  }

  @Test
  @DisplayName("actualizarDesde copia los datos editables y conserva el cliente")
  void actualizaContrato() {
    Contrato actual = contrato(INICIO, INICIO.plusDays(10), "100");
    actual.setClienteId(7L);
    Contrato cambios =
        new Contrato("Nuevo", "Otra", INICIO.plusDays(1), INICIO.plusDays(20), new BigDecimal("5"));

    actual.actualizarDesde(cambios);

    assertThat(actual.getTitulo()).isEqualTo("Nuevo");
    assertThat(actual.getDescripcion()).isEqualTo("Otra");
    assertThat(actual.getFechaInicio()).isEqualTo(INICIO.plusDays(1));
    assertThat(actual.getFechaTermino()).isEqualTo(INICIO.plusDays(20));
    assertThat(actual.getMonto()).isEqualByComparingTo("5");
    assertThat(actual.getClienteId()).isEqualTo(7L);
  }

  @Test
  @DisplayName("Cliente.actualizarDesde copia los datos editables y conserva id y estado")
  void actualizaCliente() {
    Cliente actual = new Cliente("1-9", "A", "d", "dir", "a@a.cl", "12345678");
    actual.setId(3L);
    Cliente cambios = new Cliente("2-7", "B", "e", "dir2", "b@b.cl", "87654321");

    actual.actualizarDesde(cambios);

    assertThat(actual.getId()).isEqualTo(3L);
    assertThat(actual.getRut()).isEqualTo("2-7");
    assertThat(actual.getNombre()).isEqualTo("B");
    assertThat(actual.getDescripcion()).isEqualTo("e");
    assertThat(actual.getDireccion()).isEqualTo("dir2");
    assertThat(actual.getEmail()).isEqualTo("b@b.cl");
    assertThat(actual.getTelefono()).isEqualTo("87654321");
    assertThat(actual.isActivo()).isTrue();
  }
}
