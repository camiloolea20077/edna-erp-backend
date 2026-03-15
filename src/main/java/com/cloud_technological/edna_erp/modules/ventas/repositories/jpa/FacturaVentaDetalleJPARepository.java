package com.cloud_technological.edna_erp.modules.ventas.repositories.jpa;

import com.cloud_technological.edna_erp.modules.ventas.entities.FacturaVentaDetalleEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FacturaVentaDetalleJPARepository extends JpaRepository<FacturaVentaDetalleEntity, Long> {
    List<FacturaVentaDetalleEntity> findByFacturaIdAndDeletedAtIsNull(Long facturaId);
}
