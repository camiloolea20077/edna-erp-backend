package com.cloud_technological.edna_erp.modules.ventas.repositories.jpa;

import com.cloud_technological.edna_erp.modules.ventas.entities.DevolucionVentaDetalleEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DevolucionVentaDetalleJPARepository extends JpaRepository<DevolucionVentaDetalleEntity, Long> {
    List<DevolucionVentaDetalleEntity> findByDevolucionIdAndDeletedAtIsNull(Long devolucionId);
}
