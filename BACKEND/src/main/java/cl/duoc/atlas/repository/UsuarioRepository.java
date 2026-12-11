package cl.duoc.atlas.repository;

import cl.duoc.atlas.model.Usuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a datos de usuarios (consultas parametrizadas generadas por Spring Data). */
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

  Optional<Usuario> findByNombreUsuario(String nombreUsuario);

  boolean existsByNombreUsuario(String nombreUsuario);

  List<Usuario> findAllByOrderByNombreUsuarioAsc();
}
