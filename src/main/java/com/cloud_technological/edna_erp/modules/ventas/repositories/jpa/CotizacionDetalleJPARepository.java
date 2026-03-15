package com.cloud_technological.edna_erp.modules.ventas.repositories.jpa;

import com.cloud_technological.edna_erp.modules.ventas.entities.CotizacionDetalleEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CotizacionDetalleJPARepository extends JpaRepository<CotizacionDetalleEntity, Long> {
    List<CotizacionDetalleEntity> findByCotizacionIdAndDeletedAtIsNull(Long cotizacionId);
}
