package cl.duoc.atlas.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

/** RB-1: el RUT debe tener dígito verificador válido (módulo 11). */
class RutTest {

  @ParameterizedTest
  @ValueSource(strings = {"12.345.678-5", "12345678-5", "123456785", "11.111.111-1", "9999999-3"})
  @DisplayName("acepta RUT válidos en cualquier formato")
  void aceptaRutValidos(String rut) {
    assertThat(Rut.esValido(rut)).isTrue();
  }

  @Test
  @DisplayName("acepta dígito verificador K (mayúscula o minúscula) y 0")
  void aceptaKyCero() {
    assertThat(Rut.esValido("10.000.013-K")).isTrue();
    assertThat(Rut.esValido("10000013-k")).isTrue();
    assertThat(Rut.esValido("10000004-0")).isTrue();
    assertThat(Rut.esValido("76123456-0")).isTrue();
  }

  @ParameterizedTest
  @ValueSource(
      strings = {"12.345.678-9", "12345678-K", "10000013-1", "10000004-K", "123-4", "ABCDEFGH-1"})
  @DisplayName("rechaza dígito verificador incorrecto o formato inválido")
  void rechazaRutInvalidos(String rut) {
    assertThat(Rut.esValido(rut)).isFalse();
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"   "})
  @DisplayName("rechaza RUT vacío")
  void rechazaVacio(String rut) {
    assertThat(Rut.esValido(rut)).isFalse();
  }

  @Test
  @DisplayName("rechaza cuerpos de 6 o 9 dígitos")
  void rechazaLargoIncorrecto() {
    assertThat(Rut.esValido("123456-0")).isFalse();
    assertThat(Rut.esValido("123456789-0")).isFalse();
  }

  @Test
  @DisplayName("normaliza quitando puntos y espacios y dejando el guion")
  void normaliza() {
    assertThat(Rut.normalizar("12.345.678-5")).isEqualTo("12345678-5");
    assertThat(Rut.normalizar(" 123456785 ")).isEqualTo("12345678-5");
    assertThat(Rut.normalizar("10000013-k")).isEqualTo("10000013-K");
    assertThat(Rut.normalizar("5")).isEqualTo("5");
    assertThat(Rut.normalizar("")).isNull();
    assertThat(Rut.normalizar(null)).isNull();
  }

  @Test
  @DisplayName("calcula el dígito verificador")
  void calculaDigito() {
    assertThat(Rut.calcularDigito("12345678")).isEqualTo('5');
    assertThat(Rut.calcularDigito("10000013")).isEqualTo('K');
    assertThat(Rut.calcularDigito("10000004")).isEqualTo('0');
    assertThat(Rut.calcularDigito("1000001")).isEqualTo('7');
  }
}
