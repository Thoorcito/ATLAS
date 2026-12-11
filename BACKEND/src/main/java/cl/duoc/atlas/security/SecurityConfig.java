package cl.duoc.atlas.security;

import cl.duoc.atlas.repository.UsuarioRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Configuración de Spring Security (NFR-SEG-4, NFR-SEG-9).
 *
 * <ul>
 *   <li>API sin estado: cada petición trae su JWT en el header Authorization.
 *   <li>CSRF deshabilitado de forma justificada: el token no viaja en cookies, así que el navegador
 *       no lo envía solo desde otro sitio.
 *   <li>Usuarios y auditoría: solo ADMIN (RF-2, RF-3, RF-6).
 *   <li>Lectura (GET) de clientes y contratos: ADMIN y EDITOR. Escritura: solo ADMIN (RB-7).
 *   <li>Contraseñas con bcrypt costo 12 (NFR-SEG-2).
 *   <li>Todo lo no declarado se niega (denyAll).
 * </ul>
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

  private static final int COSTO_BCRYPT = 12;
  private static final String API = "/api/v1/**";
  private static final String ADMIN = "ADMIN";

  @Bean
  public SecurityFilterChain filterChain(
      HttpSecurity http, JwtService jwtService, UsuarioRepository usuarioRepository)
      throws Exception {
    RespuestaErrorSeguridad errores = new RespuestaErrorSeguridad();
    http.csrf(AbstractHttpConfigurer::disable)
        .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(
            auth ->
                auth.requestMatchers(HttpMethod.POST, "/api/v1/auth/login")
                    .permitAll()
                    .requestMatchers(
                        "/docs",
                        "/docs/**",
                        "/swagger-ui.html",
                        "/swagger-ui/**",
                        "/v3/api-docs",
                        "/v3/api-docs/**",
                        "/actuator/health",
                        "/error")
                    .permitAll()
                    .requestMatchers(HttpMethod.POST, "/api/v1/auth/logout")
                    .authenticated()
                    .requestMatchers("/api/v1/usuarios/**", "/api/v1/auditoria/**")
                    .hasRole(ADMIN)
                    .requestMatchers(HttpMethod.GET, API)
                    .hasAnyRole(ADMIN, "EDITOR")
                    .requestMatchers(API)
                    .hasRole(ADMIN)
                    .anyRequest()
                    .denyAll())
        .exceptionHandling(e -> e.authenticationEntryPoint(errores).accessDeniedHandler(errores))
        .httpBasic(AbstractHttpConfigurer::disable)
        .formLogin(AbstractHttpConfigurer::disable)
        .logout(AbstractHttpConfigurer::disable)
        .addFilterBefore(
            new JwtAuthFilter(jwtService, usuarioRepository),
            UsernamePasswordAuthenticationFilter.class);
    return http.build();
  }

  @Bean
  public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder(COSTO_BCRYPT);
  }
}
