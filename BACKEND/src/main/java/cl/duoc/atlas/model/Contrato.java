package cl.duoc.atlas.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Contrato asociado a un único cliente (RF-5). Su estado no se guarda: se calcula a partir de la
 * fecha de término cada vez que se consulta (RB-3).
 */
@Entity
@Table(name = "contratos")
public class Contrato {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "cliente_id", nullable = false)
  private Long clienteId;

  @Column(nullable = false, length = 120)
  private String titulo;

  @Column(length = 500)
  private String descripcion;

  @Column(name = "fecha_inicio", nullable = false)
  private LocalDate fechaInicio;

  @Column(name = "fecha_termino", nullable = false)
  private LocalDate fechaTermino;

  @Column(nullable = false, precision = 14, scale = 2)
  private BigDecimal monto;

  /** Constructor requerido por JPA. */
  protected Contrato() {}

  /**
   * Crea un contrato.
   *
   * @param titulo título del contrato
   * @param descripcion descripción opcional
   * @param fechaInicio fecha de inicio
   * @param fechaTermino fecha de término
   * @param monto monto total en pesos chilenos
   */
  public Contrato(
      String titulo,
      String descripcion,
      LocalDate fechaInicio,
      LocalDate fechaTermino,
      BigDecimal monto) {
    this.titulo = titulo;
    this.descripcion = descripcion;
    this.fechaInicio = fechaInicio;
    this.fechaTermino = fechaTermino;
    this.monto = monto;
  }

  /**
   * Indica si las fechas son coherentes (RB-5).
   *
   * @return true si ambas fechas existen y la de término no es anterior a la de inicio
   */
  public boolean tieneFechasValidas() {
    return fechaInicio != null && fechaTermino != null && !fechaTermino.isBefore(fechaInicio);
  }

  /**
   * Indica si el monto es válido (RB-6).
   *
   * @return true si el monto existe y es mayor que cero
   */
  public boolean tieneMontoValido() {
    return monto != null && monto.signum() > 0;
  }

  /**
   * Calcula el estado del contrato a la fecha indicada (RB-3).
   *
   * @param hoy fecha de referencia
   * @return ACTIVO, POR_VENCER o EXPIRADO
   */
  public EstadoContrato estado(LocalDate hoy) {
    return EstadoContrato.calcular(fechaTermino, hoy);
  }

  /**
   * Copia los datos editables desde otro contrato. El cliente asociado no cambia (RF-5).
   *
   * @param cambios contrato con los nuevos datos
   */
  public void actualizarDesde(Contrato cambios) {
    this.titulo = cambios.getTitulo();
    this.descripcion = cambios.getDescripcion();
    this.fechaInicio = cambios.getFechaInicio();
    this.fechaTermino = cambios.getFechaTermino();
    this.monto = cambios.getMonto();
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public Long getClienteId() {
    return clienteId;
  }

  public void setClienteId(Long clienteId) {
    this.clienteId = clienteId;
  }

  public String getTitulo() {
    return titulo;
  }

  public String getDescripcion() {
    return descripcion;
  }

  public LocalDate getFechaInicio() {
    return fechaInicio;
  }

  public LocalDate getFechaTermino() {
    return fechaTermino;
  }

  public BigDecimal getMonto() {
    return monto;
  }
}
