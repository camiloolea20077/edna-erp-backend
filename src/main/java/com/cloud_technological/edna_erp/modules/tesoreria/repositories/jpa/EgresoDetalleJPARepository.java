package com.cloud_technological.edna_erp.modules.tesoreria.repositories.jpa;

import com.cloud_technological.edna_erp.modules.tesoreria.entities.EgresoDetalleEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EgresoDetalleJPARepository extends JpaRepository<EgresoDetalleEntity, Long> {
}
