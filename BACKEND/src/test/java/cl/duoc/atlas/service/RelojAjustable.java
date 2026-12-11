package cl.duoc.atlas.service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;

/** Reloj de pruebas que se puede adelantar (para probar bloqueos y expiraciones). */
public final class RelojAjustable extends Clock {

  private Instant ahora;
  private final ZoneId zona;

  public RelojAjustable(Instant inicio) {
    this(inicio, ZoneId.of("America/Santiago"));
  }

  private RelojAjustable(Instant inicio, ZoneId zona) {
    this.ahora = inicio;
    this.zona = zona;
  }

  /**
   * Adelanta el reloj.
   *
   * @param duracion tiempo a avanzar
   */
  public void avanzar(Duration duracion) {
    ahora = ahora.plus(duracion);
  }

  @Override
  public ZoneId getZone() {
    return zona;
  }

  @Override
  public Clock withZone(ZoneId nuevaZona) {
    return new RelojAjustable(ahora, nuevaZona);
  }

  @Override
  public Instant instant() {
    return ahora;
  }
}
