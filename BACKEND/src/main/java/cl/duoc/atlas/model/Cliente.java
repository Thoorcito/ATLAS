package cl.duoc.atlas.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Cliente de la empresa (RF-4).
 *
 * <p>La eliminación es lógica (RB-4): un cliente eliminado queda con {@code activo = false}, deja
 * de mostrarse y se conserva para la trazabilidad.
 */
@Entity
@Table(name = "clientes")
public class Cliente {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true, length = 12)
  private String rut;

  @Column(nullable = false, length = 100)
  private String nombre;

  @Column(length = 255)
  private String descripcion;

  @Column(nullable = false, length = 150)
  private String direccion;

  @Column(nullable = false, length = 120)
  private String email;

  @Column(nullable = false, length = 13)
  private String telefono;

  @Column(nullable = false)
  private boolean activo = true;

  /** Constructor requerido por JPA y por los DTO de entrada. */
  public Cliente() {}

  /**
   * Crea un cliente activo con todos sus datos.
   *
   * @param rut RUT
   * @param nombre nombre o razón social
   * @param descripcion descripción opcional
   * @param direccion dirección
   * @param email correo de contacto
   * @param telefono teléfono de contacto
   */
  public Cliente(
      String rut,
      String nombre,
      String descripcion,
      String direccion,
      String email,
      String telefono) {
    this.rut = rut;
    this.nombre = nombre;
    this.descripcion = descripcion;
    this.direccion = direccion;
    this.email = email;
    this.telefono = telefono;
    this.activo = true;
  }

  /**
   * Copia los datos editables desde otro cliente (RF-4, edición).
   *
   * @param cambios cliente con los nuevos datos
   */
  public void actualizarDesde(Cliente cambios) {
    this.rut = cambios.getRut();
    this.nombre = cambios.getNombre();
    this.descripcion = cambios.getDescripcion();
    this.direccion = cambios.getDireccion();
    this.email = cambios.getEmail();
    this.telefono = cambios.getTelefono();
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getRut() {
    return rut;
  }

  public void setRut(String rut) {
    this.rut = rut;
  }

  public String getNombre() {
    return nombre;
  }

  public void setNombre(String nombre) {
    this.nombre = nombre;
  }

  public String getDescripcion() {
    return descripcion;
  }

  public void setDescripcion(String descripcion) {
    this.descripcion = descripcion;
  }

  public String getDireccion() {
    return direccion;
  }

  public void setDireccion(String direccion) {
    this.direccion = direccion;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public String getTelefono() {
    return telefono;
  }

  public void setTelefono(String telefono) {
    this.telefono = telefono;
  }

  public boolean isActivo() {
    return activo;
  }

  public void setActivo(boolean activo) {
    this.activo = activo;
  }
}
