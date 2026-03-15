package com.cloud_technological.edna_erp.modules.compras.repositories.jpa;

import com.cloud_technological.edna_erp.modules.compras.entities.DevolucionCompraDetalleEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DevolucionCompraDetalleJPARepository extends JpaRepository<DevolucionCompraDetalleEntity, Long> {
    List<DevolucionCompraDetalleEntity> findByDevolucionIdAndDeletedAtIsNull(Long devolucionId);
}
