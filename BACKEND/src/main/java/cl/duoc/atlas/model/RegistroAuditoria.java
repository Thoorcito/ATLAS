package cl.duoc.atlas.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/**
 * Evento del registro de auditoría (RF-6).
 *
 * <p>Por diseño no guarda datos personales de los clientes (Ley 19.628 y Ley 21.719): solo quién
 * hizo la acción, cuál, sobre qué tipo de recurso, su id y cuándo.
 */
@Entity
@Table(name = "auditoria")
public class RegistroAuditoria {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private Instant fecha;

  @Column(nullable = false, length = 50)
  private String usuario;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 30)
  private AccionAuditoria accion;

  @Column(length = 30)
  private String recurso;

  @Column(name = "recurso_id")
  private Long recursoId;

  /** Constructor requerido por JPA. */
  protected RegistroAuditoria() {}

  /**
   * Crea un evento de auditoría.
   *
   * @param fecha instante del evento
   * @param usuario usuario que ejecutó la acción
   * @param accion acción realizada
   * @param recurso tipo de recurso afectado (puede ser null)
   * @param recursoId id del recurso afectado (puede ser null)
   */
  public RegistroAuditoria(
      Instant fecha, String usuario, AccionAuditoria accion, String recurso, Long recursoId) {
    this.fecha = fecha;
    this.usuario = usuario;
    this.accion = accion;
    this.recurso = recurso;
    this.recursoId = recursoId;
  }

  public Long getId() {
    return id;
  }

  public Instant getFecha() {
    return fecha;
  }

  public String getUsuario() {
    return usuario;
  }

  public AccionAuditoria getAccion() {
    return accion;
  }

  public String getRecurso() {
    return recurso;
  }

  public Long getRecursoId() {
    return recursoId;
  }
}
