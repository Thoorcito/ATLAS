package cl.duoc.atlas.security;

import java.time.Instant;

/**
 * Datos de un JWT cuya firma, expiración y estado (no revocado) fueron verificados.
 *
 * @param nombreUsuario usuario del token (claim sub)
 * @param rol rol del usuario al emitir el token (claim rol)
 * @param jti identificador único del token
 * @param expiraEn instante de expiración
 */
public record TokenValido(String nombreUsuario, String rol, String jti, Instant expiraEn) {}
