package cl.duoc.atlas.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Política de contraseñas para el registro de usuarios (RF-2, NFR-SEG-2, ISO/IEC 27001 A.5.17).
 *
 * <p>Una contraseña es aceptada si tiene entre {@value #LARGO_MINIMO} y {@value #LARGO_MAXIMO}
 * caracteres, al menos una mayúscula, una minúscula, un número y un símbolo, y no contiene el
 * nombre de usuario. El máximo de 72 caracteres es el límite que procesa bcrypt.
 */
public final class PoliticaContrasena {

  /** Largo mínimo exigido. */
  public static final int LARGO_MINIMO = 12;

  /** Largo máximo que procesa bcrypt. */
  public static final int LARGO_MAXIMO = 72;

  private PoliticaContrasena() {}

  /**
   * Revisa la contraseña y devuelve las reglas que no cumple.
   *
   * @param contrasena contraseña en claro
   * @param nombreUsuario nombre del usuario que la usará
   * @return lista vacía si cumple la política; si no, la descripción de cada regla incumplida
   */
  public static List<String> incumplimientos(String contrasena, String nombreUsuario) {
    List<String> errores = new ArrayList<>();
    String valor = contrasena == null ? "" : contrasena;
    if (valor.length() < LARGO_MINIMO || valor.length() > LARGO_MAXIMO) {
      errores.add("entre " + LARGO_MINIMO + " y " + LARGO_MAXIMO + " caracteres");
    }
    if (valor.chars().noneMatch(Character::isUpperCase)) {
      errores.add("al menos una mayúscula");
    }
    if (valor.chars().noneMatch(Character::isLowerCase)) {
      errores.add("al menos una minúscula");
    }
    if (valor.chars().noneMatch(Character::isDigit)) {
      errores.add("al menos un número");
    }
    if (valor.chars().allMatch(Character::isLetterOrDigit)) {
      errores.add("al menos un símbolo");
    }
    if (nombreUsuario != null
        && !nombreUsuario.isBlank()
        && valor.toLowerCase(Locale.ROOT).contains(nombreUsuario.toLowerCase(Locale.ROOT))) {
      errores.add("no contener el nombre de usuario");
    }
    return errores;
  }

  /**
   * Indica si la contraseña cumple la política.
   *
   * @param contrasena contraseña en claro
   * @param nombreUsuario nombre del usuario
   * @return true si no hay incumplimientos
   */
  public static boolean cumple(String contrasena, String nombreUsuario) {
    return incumplimientos(contrasena, nombreUsuario).isEmpty();
  }
}
