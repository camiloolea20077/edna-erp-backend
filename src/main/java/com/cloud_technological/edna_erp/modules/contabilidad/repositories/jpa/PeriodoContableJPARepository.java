package com.cloud_technological.edna_erp.modules.contabilidad.repositories.jpa;

import com.cloud_technological.edna_erp.modules.contabilidad.entities.PeriodoContableEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface PeriodoContableJPARepository extends JpaRepository<PeriodoContableEntity, Long> {
    Optional<PeriodoContableEntity> findByIdAndEmpresaIdAndDeletedAtIsNull(Long id, Long empresaId);
    boolean existsByEmpresaIdAndEstadoAndDeletedAtIsNull(Long empresaId, Short estado);
}
