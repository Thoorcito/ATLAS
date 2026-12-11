package cl.duoc.atlas.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** RF-2 / NFR-SEG-2: política de contraseñas del registro de usuarios. */
class PoliticaContrasenaTest {

  @Test
  @DisplayName("acepta una contraseña que cumple todas las reglas")
  void aceptaContrasenaSegura() {
    assertThat(PoliticaContrasena.incumplimientos("Clave#Segura2027", "mperez")).isEmpty();
    assertThat(PoliticaContrasena.cumple("Clave#Segura2027", "mperez")).isTrue();
  }

  @Test
  @DisplayName("exige al menos 12 caracteres (11 no basta, 12 sí)")
  void largoMinimo() {
    assertThat(PoliticaContrasena.incumplimientos("Abcdefg#123", "x"))
        .containsExactly("entre 12 y 72 caracteres");
    assertThat(PoliticaContrasena.incumplimientos("Abcdefg#1234", "x")).isEmpty();
  }

  @Test
  @DisplayName("rechaza más de 72 caracteres (límite de bcrypt)")
  void largoMaximo() {
    String larga = "Aa1#" + "x".repeat(69);
    assertThat(larga).hasSize(73);
    assertThat(PoliticaContrasena.incumplimientos(larga, "u"))
        .containsExactly("entre 12 y 72 caracteres");
    assertThat(PoliticaContrasena.incumplimientos(larga.substring(0, 72), "u")).isEmpty();
  }

  @Test
  @DisplayName("informa cada regla que falta")
  void informaCadaRegla() {
    assertThat(PoliticaContrasena.incumplimientos("abcdefghijk#1", "u"))
        .containsExactly("al menos una mayúscula");
    assertThat(PoliticaContrasena.incumplimientos("ABCDEFGHIJK#1", "u"))
        .containsExactly("al menos una minúscula");
    assertThat(PoliticaContrasena.incumplimientos("Abcdefghijk#x", "u"))
        .containsExactly("al menos un número");
    assertThat(PoliticaContrasena.incumplimientos("Abcdefghijk12", "u"))
        .containsExactly("al menos un símbolo");
  }

  @Test
  @DisplayName("rechaza contraseñas que contienen el nombre de usuario (sin importar mayúsculas)")
  void noContieneUsuario() {
    assertThat(PoliticaContrasena.incumplimientos("MPerez#2027xx", "mperez"))
        .containsExactly("no contener el nombre de usuario");
    assertThat(PoliticaContrasena.incumplimientos("Clave#Segura2027", "")).isEmpty();
    assertThat(PoliticaContrasena.incumplimientos("Clave#Segura2027", null)).isEmpty();
  }

  @Test
  @DisplayName("una contraseña nula incumple todas las reglas de contenido")
  void contrasenaNula() {
    assertThat(PoliticaContrasena.incumplimientos(null, "u")).hasSize(5);
    assertThat(PoliticaContrasena.cumple(null, "u")).isFalse();
  }
}
