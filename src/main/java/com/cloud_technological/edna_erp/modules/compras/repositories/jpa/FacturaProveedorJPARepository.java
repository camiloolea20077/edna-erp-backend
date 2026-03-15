package com.cloud_technological.edna_erp.modules.compras.repositories.jpa;

import com.cloud_technological.edna_erp.modules.compras.entities.FacturaProveedorEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FacturaProveedorJPARepository extends JpaRepository<FacturaProveedorEntity, Long> {
    boolean existsByNumeroDocumentoAndEmpresaIdAndDeletedAtIsNull(String numeroDocumento, Long empresaId);
    Optional<FacturaProveedorEntity> findByIdAndEmpresaIdAndDeletedAtIsNull(Long id, Long empresaId);
}
