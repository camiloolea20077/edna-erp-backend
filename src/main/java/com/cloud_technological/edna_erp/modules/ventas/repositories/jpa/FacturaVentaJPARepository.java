package com.cloud_technological.edna_erp.modules.ventas.repositories.jpa;

import com.cloud_technological.edna_erp.modules.ventas.entities.FacturaVentaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FacturaVentaJPARepository extends JpaRepository<FacturaVentaEntity, Long> {
    boolean existsByNumeroDocumentoAndEmpresaIdAndDeletedAtIsNull(String numeroDocumento, Long empresaId);
    Optional<FacturaVentaEntity> findByIdAndEmpresaIdAndDeletedAtIsNull(Long id, Long empresaId);
}
