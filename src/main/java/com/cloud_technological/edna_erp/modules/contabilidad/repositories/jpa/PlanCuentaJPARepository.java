package com.cloud_technological.edna_erp.modules.contabilidad.repositories.jpa;

import com.cloud_technological.edna_erp.modules.contabilidad.entities.PlanCuentaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface PlanCuentaJPARepository extends JpaRepository<PlanCuentaEntity, Long> {
    Optional<PlanCuentaEntity> findByIdAndEmpresaIdAndDeletedAtIsNull(Long id, Long empresaId);
    boolean existsByCodigoAndEmpresaIdAndDeletedAtIsNull(String codigo, Long empresaId);
    boolean existsByCuentaPadreIdAndDeletedAtIsNull(Long cuentaPadreId);
}
