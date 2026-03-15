package com.cloud_technological.edna_erp.modules.compras.repositories.jpa;

import com.cloud_technological.edna_erp.modules.compras.entities.TrasladoInventarioDetalleEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TrasladoInventarioDetalleJPARepository extends JpaRepository<TrasladoInventarioDetalleEntity, Long> {
    List<TrasladoInventarioDetalleEntity> findByTrasladoIdAndDeletedAtIsNull(Long trasladoId);
    Optional<TrasladoInventarioDetalleEntity> findByIdAndTrasladoIdAndDeletedAtIsNull(Long id, Long trasladoId);
}
