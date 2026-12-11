package cl.duoc.atlas.config;

import cl.duoc.atlas.model.Cliente;
import cl.duoc.atlas.model.Contrato;
import cl.duoc.atlas.model.Rol;
import cl.duoc.atlas.model.Usuario;
import cl.duoc.atlas.repository.ClienteRepository;
import cl.duoc.atlas.repository.ContratoRepository;
import cl.duoc.atlas.repository.UsuarioRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Carga inicial al arrancar.
 *
 * <ul>
 *   <li>Usuarios "admin" (ADMIN) y "editor" (EDITOR) con la contraseña de las variables
 *       ATLAS_ADMIN_PASSWORD y ATLAS_EDITOR_PASSWORD, guardada como hash bcrypt.
 *   <li>Opcional (atlas.datos-demo=true): tres clientes de ejemplo con un contrato en cada estado,
 *       con fechas relativas a hoy para que los estados sean siempre los mismos.
 * </ul>
 */
@Component
public class DatosIniciales implements ApplicationRunner {

  private static final Logger LOG = LoggerFactory.getLogger(DatosIniciales.class);
  private static final String RUT_DEMO = "76123456-0";

  private final UsuarioRepository usuarioRepository;
  private final ClienteRepository clienteRepository;
  private final ContratoRepository contratoRepository;
  private final PasswordEncoder passwordEncoder;
  private final Clock clock;
  private final String passwordAdmin;
  private final String passwordEditor;
  private final boolean datosDemo;

  public DatosIniciales(
      UsuarioRepository usuarioRepository,
      ClienteRepository clienteRepository,
      ContratoRepository contratoRepository,
      PasswordEncoder passwordEncoder,
      Clock clock,
      @Value("${atlas.usuarios.admin-password}") String passwordAdmin,
      @Value("${atlas.usuarios.editor-password}") String passwordEditor,
      @Value("${atlas.datos-demo:false}") boolean datosDemo) {
    this.usuarioRepository = usuarioRepository;
    this.clienteRepository = clienteRepository;
    this.contratoRepository = contratoRepository;
    this.passwordEncoder = passwordEncoder;
    this.clock = clock;
    this.passwordAdmin = passwordAdmin;
    this.passwordEditor = passwordEditor;
    this.datosDemo = datosDemo;
  }

  @Override
  public void run(ApplicationArguments args) {
    crearUsuarioSiNoExiste("admin", "Administrador Atlas", passwordAdmin, Rol.ADMIN);
    crearUsuarioSiNoExiste("editor", "Editor Atlas", passwordEditor, Rol.EDITOR);
    if (datosDemo && clienteRepository.findByRut(RUT_DEMO).isEmpty()) {
      cargarDemo();
    }
  }

  private void crearUsuarioSiNoExiste(
      String nombre, String nombreCompleto, String password, Rol rol) {
    if (usuarioRepository.findByNombreUsuario(nombre).isEmpty()) {
      usuarioRepository.save(
          new Usuario(
              nombre, nombreCompleto, passwordEncoder.encode(password), rol, clock.instant()));
      LOG.info("Usuario inicial creado: {} ({})", nombre, rol);
    }
  }

  private void cargarDemo() {
    LocalDate hoy = LocalDate.now(clock);
    Cliente ferreteria =
        guardar(RUT_DEMO, "Ferretería Los Andes", "Av. Matta 500, Santiago", "56911111111");
    Cliente panaderia =
        guardar("77654321-7", "Panadería La Espiga", "Calle Larga 45, Maipú", "56922222222");
    guardar("78111222-4", "Constructora Sur", "Ruta 5 Sur km 20, Rancagua", "56933333333");
    contrato(ferreteria, "Suministro anual", hoy.minusDays(60), hoy.plusDays(300), "12000000");
    contrato(ferreteria, "Mantención de bodega", hoy.minusDays(300), hoy.plusDays(15), "850000");
    contrato(panaderia, "Arriendo de horno", hoy.minusDays(400), hoy.minusDays(10), "2400000");
    LOG.info("Datos de demostración cargados (3 clientes, 3 contratos)");
  }

  private Cliente guardar(String rut, String nombre, String direccion, String telefono) {
    return clienteRepository.save(
        new Cliente(
            rut, nombre, "Cliente de demostración", direccion, "contacto@ejemplo.cl", telefono));
  }

  private void contrato(
      Cliente cliente, String titulo, LocalDate inicio, LocalDate termino, String monto) {
    Contrato nuevo =
        new Contrato(titulo, "Contrato de demostración", inicio, termino, new BigDecimal(monto));
    nuevo.setClienteId(cliente.getId());
    contratoRepository.save(nuevo);
  }
}
