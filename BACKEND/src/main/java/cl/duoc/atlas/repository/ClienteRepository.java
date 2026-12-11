package cl.duoc.atlas.repository;

import cl.duoc.atlas.model.Cliente;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Acceso a datos de clientes. Spring Data genera consultas parametrizadas y escapa los comodines
 * del LIKE, lo que protege el buscador contra inyección SQL (A03, CP-SEG-07).
 */
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

  Optional<Cliente> findByRut(String rut);

  Page<Cliente> findByActivoTrueAndNombreContainingIgnoreCase(String nombre, Pageable pageable);
}
