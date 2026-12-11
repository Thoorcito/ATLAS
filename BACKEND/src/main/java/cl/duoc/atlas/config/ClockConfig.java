package cl.duoc.atlas.config;

import java.time.Clock;
import java.time.ZoneId;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Reloj de la aplicación. Se fija la zona horaria de Chile para que el estado de los contratos no
 * dependa de la zona del servidor (lección del INC-16 de la EP3), y se inyecta para poder probar
 * las reglas con fechas fijas.
 */
@Configuration
public class ClockConfig {

  /** Zona horaria del negocio. */
  public static final ZoneId ZONA = ZoneId.of("America/Santiago");

  @Bean
  public Clock clock() {
    return Clock.system(ZONA);
  }
}
