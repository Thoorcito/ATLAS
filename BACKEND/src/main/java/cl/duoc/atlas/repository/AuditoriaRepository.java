package cl.duoc.atlas.repository;

import cl.duoc.atlas.model.AccionAuditoria;
import cl.duoc.atlas.model.RegistroAuditoria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso al registro de auditoría (RF-6). */
public interface AuditoriaRepository extends JpaRepository<RegistroAuditoria, Long> {

  Page<RegistroAuditoria> findByAccion(AccionAuditoria accion, Pageable pageable);
}
