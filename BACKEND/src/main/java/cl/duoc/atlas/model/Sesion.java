package cl.duoc.atlas.model;

import java.time.Instant;

/**
 * Sesión emitida al iniciar sesión: un JWT de acceso de corta duración (NFR-SEG-9).
 *
 * @param token JWT firmado
 * @param expiraEn instante de expiración del token
 * @param nombreUsuario usuario autenticado
 * @param rol rol del usuario
 */
public record Sesion(String token, Instant expiraEn, String nombreUsuario, Rol rol) {}
