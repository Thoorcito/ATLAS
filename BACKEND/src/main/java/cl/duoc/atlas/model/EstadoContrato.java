package cl.duoc.atlas.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Estado de un contrato calculado según su fecha de término (RF-5, RB-3). */
public enum EstadoContrato {
  ACTIVO,
  POR_VENCER,
  EXPIRADO;

  /** Días antes del término en que un contrato pasa a "por vencer". */
  public static final int DIAS_AVISO = 30;

  /**
   * Calcula el estado de un contrato.
   *
   * <ul>
   *   <li>EXPIRADO: la fecha de término ya pasó.
   *   <li>POR_VENCER: faltan {@value #DIAS_AVISO} días o menos para el término.
   *   <li>ACTIVO: en cualquier otro caso.
   * </ul>
   *
   * @param fechaTermino fecha de término del contrato
   * @param hoy fecha de referencia
   * @return el estado calculado
   */
  public static EstadoContrato calcular(LocalDate fechaTermino, LocalDate hoy) {
    if (hoy.isAfter(fechaTermino)) {
      return EXPIRADO;
    }
    long diasRestantes = ChronoUnit.DAYS.between(hoy, fechaTermino);
    if (diasRestantes <= DIAS_AVISO) {
      return POR_VENCER;
    }
    return ACTIVO;
  }
}
