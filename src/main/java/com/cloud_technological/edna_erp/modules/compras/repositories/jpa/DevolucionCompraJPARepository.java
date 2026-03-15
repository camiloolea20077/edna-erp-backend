package com.cloud_technological.edna_erp.modules.compras.repositories.jpa;

import com.cloud_technological.edna_erp.modules.compras.entities.DevolucionCompraEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DevolucionCompraJPARepository extends JpaRepository<DevolucionCompraEntity, Long> {
    boolean existsByNumeroDocumentoAndEmpresaIdAndDeletedAtIsNull(String numeroDocumento, Long empresaId);
    Optional<DevolucionCompraEntity> findByIdAndEmpresaIdAndDeletedAtIsNull(Long id, Long empresaId);
}
