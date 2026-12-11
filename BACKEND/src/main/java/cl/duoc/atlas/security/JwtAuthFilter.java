package cl.duoc.atlas.security;

import cl.duoc.atlas.model.Usuario;
import cl.duoc.atlas.repository.UsuarioRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Lee el header {@code Authorization: Bearer <jwt>}, valida el token y deja al usuario con su rol
 * en el contexto de seguridad.
 *
 * <p>Además del token, revisa en la base de datos que el usuario siga activo y toma el rol vigente:
 * si un administrador desactiva una cuenta (RF-3) sus tokens dejan de servir de inmediato. Si el
 * token falta o no es válido, la petición sigue como anónima y Spring Security responde 401.
 */
public class JwtAuthFilter extends OncePerRequestFilter {

  /** Prefijo del header Authorization. */
  public static final String PREFIJO = "Bearer ";

  private final JwtService jwtService;
  private final UsuarioRepository usuarioRepository;

  public JwtAuthFilter(JwtService jwtService, UsuarioRepository usuarioRepository) {
    this.jwtService = jwtService;
    this.usuarioRepository = usuarioRepository;
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {
    String cabecera = request.getHeader(HttpHeaders.AUTHORIZATION);
    if (cabecera != null && cabecera.startsWith(PREFIJO)) {
      jwtService
          .validar(cabecera.substring(PREFIJO.length()))
          .flatMap(token -> usuarioRepository.findByNombreUsuario(token.nombreUsuario()))
          .filter(Usuario::isActivo)
          .ifPresent(this::autenticar);
    }
    filterChain.doFilter(request, response);
  }

  private void autenticar(Usuario usuario) {
    UsernamePasswordAuthenticationToken autenticacion =
        UsernamePasswordAuthenticationToken.authenticated(
            usuario.getNombreUsuario(),
            "",
            List.of(new SimpleGrantedAuthority("ROLE_" + usuario.getRol().name())));
    SecurityContextHolder.getContext().setAuthentication(autenticacion);
  }
}
