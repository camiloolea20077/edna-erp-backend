package com.cloud_technological.edna_erp.modules.ventas.repositories.jpa;

import com.cloud_technological.edna_erp.modules.ventas.entities.CotizacionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CotizacionJPARepository extends JpaRepository<CotizacionEntity, Long> {
    boolean existsByNumeroDocumentoAndEmpresaIdAndDeletedAtIsNull(String numeroDocumento, Long empresaId);
    Optional<CotizacionEntity> findByIdAndEmpresaIdAndDeletedAtIsNull(Long id, Long empresaId);
}
