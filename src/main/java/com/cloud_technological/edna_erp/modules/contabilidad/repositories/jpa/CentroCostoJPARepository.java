package com.cloud_technological.edna_erp.modules.contabilidad.repositories.jpa;

import com.cloud_technological.edna_erp.modules.contabilidad.entities.CentroCostoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CentroCostoJPARepository extends JpaRepository<CentroCostoEntity, Long> {
    Optional<CentroCostoEntity> findByIdAndEmpresaIdAndDeletedAtIsNull(Long id, Long empresaId);
    boolean existsByCodigoAndEmpresaIdAndDeletedAtIsNull(String codigo, Long empresaId);
    boolean existsByCentroPadreIdAndDeletedAtIsNull(Long centroPadreId);
}
