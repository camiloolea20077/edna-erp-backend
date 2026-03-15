package com.cloud_technological.edna_erp.modules.ventas.repositories.jpa;

import com.cloud_technological.edna_erp.modules.ventas.entities.DevolucionVentaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DevolucionVentaJPARepository extends JpaRepository<DevolucionVentaEntity, Long> {
    boolean existsByNumeroDocumentoAndEmpresaIdAndDeletedAtIsNull(String numeroDocumento, Long empresaId);
    Optional<DevolucionVentaEntity> findByIdAndEmpresaIdAndDeletedAtIsNull(Long id, Long empresaId);
}
