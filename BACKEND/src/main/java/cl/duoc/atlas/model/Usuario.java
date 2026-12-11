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
 * Usuario interno que puede iniciar sesión (RF-1, RF-2, RF-3). La contraseña nunca se guarda en
 * claro: solo su hash bcrypt (NFR-SEG-2).
 */
@Entity
@Table(name = "usuarios")
public class Usuario {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "nombre_usuario", nullable = false, unique = true, length = 50)
  private String nombreUsuario;

  @Column(name = "nombre_completo", nullable = false, length = 100)
  private String nombreCompleto;

  @Column(name = "hash_contrasena", nullable = false, length = 100)
  private String hashContrasena;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private Rol rol;

  @Column(nullable = false)
  private boolean activo = true;

  @Column(name = "creado_en", nullable = false)
  private Instant creadoEn;

  /** Constructor requerido por JPA. */
  protected Usuario() {}

  /**
   * Crea un usuario activo.
   *
   * @param nombreUsuario nombre de inicio de sesión (en minúsculas)
   * @param nombreCompleto nombre de la persona
   * @param hashContrasena hash bcrypt de la contraseña
   * @param rol rol asignado
   * @param creadoEn instante de creación
   */
  public Usuario(
      String nombreUsuario,
      String nombreCompleto,
      String hashContrasena,
      Rol rol,
      Instant creadoEn) {
    this.nombreUsuario = nombreUsuario;
    this.nombreCompleto = nombreCompleto;
    this.hashContrasena = hashContrasena;
    this.rol = rol;
    this.creadoEn = creadoEn;
    this.activo = true;
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getNombreUsuario() {
    return nombreUsuario;
  }

  public String getNombreCompleto() {
    return nombreCompleto;
  }

  public String getHashContrasena() {
    return hashContrasena;
  }

  public Rol getRol() {
    return rol;
  }

  public boolean isActivo() {
    return activo;
  }

  public void setActivo(boolean activo) {
    this.activo = activo;
  }

  public Instant getCreadoEn() {
    return creadoEn;
  }
}
