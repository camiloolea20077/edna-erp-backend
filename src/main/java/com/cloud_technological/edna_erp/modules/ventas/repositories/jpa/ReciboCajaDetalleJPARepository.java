package com.cloud_technological.edna_erp.modules.ventas.repositories.jpa;

import com.cloud_technological.edna_erp.modules.ventas.entities.ReciboCajaDetalleEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReciboCajaDetalleJPARepository extends JpaRepository<ReciboCajaDetalleEntity, Long> {
    List<ReciboCajaDetalleEntity> findByReciboId(Long reciboId);
}
