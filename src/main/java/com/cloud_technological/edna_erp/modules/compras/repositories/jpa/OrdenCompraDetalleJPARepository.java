package com.cloud_technological.edna_erp.modules.compras.repositories.jpa;

import com.cloud_technological.edna_erp.modules.compras.entities.OrdenCompraDetalleEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrdenCompraDetalleJPARepository extends JpaRepository<OrdenCompraDetalleEntity, Long> {
    List<OrdenCompraDetalleEntity> findByOrdenCompraIdAndDeletedAtIsNull(Long ordenCompraId);
    Optional<OrdenCompraDetalleEntity> findByIdAndOrdenCompraIdAndDeletedAtIsNull(Long id, Long ordenCompraId);
}
