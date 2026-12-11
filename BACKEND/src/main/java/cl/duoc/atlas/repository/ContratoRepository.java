package cl.duoc.atlas.repository;

import cl.duoc.atlas.model.Contrato;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a datos de contratos. */
public interface ContratoRepository extends JpaRepository<Contrato, Long> {

  List<Contrato> findByClienteIdOrderByFechaTerminoAsc(Long clienteId);
}
