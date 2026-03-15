package com.cloud_technological.edna_erp.modules.core.notificaciones.repositories.jpa;

import com.cloud_technological.edna_erp.modules.core.notificaciones.entities.NotificacionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface NotificacionJPARepository extends JpaRepository<NotificacionEntity, Long> {
    Optional<NotificacionEntity> findByIdAndUsuarioIdAndEmpresaId(Long id, Long usuarioId, Long empresaId);
    int countByUsuarioIdAndEmpresaIdAndLeida(Long usuarioId, Long empresaId, Short leida);
}
