package com.cloud_technological.edna_erp.modules.compras.repositories.jpa;

import com.cloud_technological.edna_erp.modules.compras.entities.FacturaProveedorDetalleEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FacturaProveedorDetalleJPARepository extends JpaRepository<FacturaProveedorDetalleEntity, Long> {
    List<FacturaProveedorDetalleEntity> findByFacturaProveedorIdAndDeletedAtIsNull(Long facturaProveedorId);
    Optional<FacturaProveedorDetalleEntity> findByIdAndFacturaProveedorIdAndDeletedAtIsNull(Long id, Long facturaProveedorId);
}
