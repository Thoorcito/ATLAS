package cl.duoc.atlas.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** RB-3: el estado se calcula con la fecha de término (aviso de 30 días). */
class EstadoContratoTest {

  private static final LocalDate HOY = LocalDate.of(2026, 12, 10);

  @Test
  @DisplayName("ACTIVO cuando faltan más de 30 días")
  void activo() {
    assertThat(EstadoContrato.calcular(HOY.plusDays(31), HOY)).isEqualTo(EstadoContrato.ACTIVO);
    assertThat(EstadoContrato.calcular(HOY.plusDays(300), HOY)).isEqualTo(EstadoContrato.ACTIVO);
  }

  @Test
  @DisplayName("POR_VENCER justo en el límite de 30 días y el mismo día de término")
  void porVencer() {
    assertThat(EstadoContrato.calcular(HOY.plusDays(30), HOY)).isEqualTo(EstadoContrato.POR_VENCER);
    assertThat(EstadoContrato.calcular(HOY.plusDays(1), HOY)).isEqualTo(EstadoContrato.POR_VENCER);
    assertThat(EstadoContrato.calcular(HOY, HOY)).isEqualTo(EstadoContrato.POR_VENCER);
  }

  @Test
  @DisplayName("EXPIRADO desde el día siguiente al término")
  void expirado() {
    assertThat(EstadoContrato.calcular(HOY.minusDays(1), HOY)).isEqualTo(EstadoContrato.EXPIRADO);
    assertThat(EstadoContrato.calcular(HOY.minusYears(1), HOY)).isEqualTo(EstadoContrato.EXPIRADO);
  }
}
