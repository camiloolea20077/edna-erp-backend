package com.cloud_technological.edna_erp.modules.ventas.repositories.jpa;

import com.cloud_technological.edna_erp.modules.ventas.entities.PedidoDetalleEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PedidoDetalleJPARepository extends JpaRepository<PedidoDetalleEntity, Long> {
    List<PedidoDetalleEntity> findByPedidoIdAndDeletedAtIsNull(Long pedidoId);
}
