package com.cloud_technological.edna_erp.modules.seguridad.permisos.repositories.jpa;

import com.cloud_technological.edna_erp.modules.seguridad.permisos.entities.PermisoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface PermisoJPARepository extends JpaRepository<PermisoEntity, Long> {
    boolean existsByCodigoIgnoreCaseAndDeletedAtIsNull(String codigo);
    boolean existsByCodigoIgnoreCaseAndIdNotAndDeletedAtIsNull(String codigo, Long id);
    Optional<PermisoEntity> findByIdAndDeletedAtIsNull(Long id);
}
