package com.cloud_technological.edna_erp.modules.compras.repositories.jpa;

import com.cloud_technological.edna_erp.modules.compras.entities.OrdenCompraEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OrdenCompraJPARepository extends JpaRepository<OrdenCompraEntity, Long> {
    boolean existsByNumeroDocumentoAndEmpresaIdAndDeletedAtIsNull(String numeroDocumento, Long empresaId);
    Optional<OrdenCompraEntity> findByIdAndEmpresaIdAndDeletedAtIsNull(Long id, Long empresaId);
}
