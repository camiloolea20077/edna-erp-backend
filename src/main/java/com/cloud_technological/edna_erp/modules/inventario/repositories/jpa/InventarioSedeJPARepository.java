package com.cloud_technological.edna_erp.modules.inventario.repositories.jpa;

import com.cloud_technological.edna_erp.modules.inventario.entities.InventarioSedeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface InventarioSedeJPARepository extends JpaRepository<InventarioSedeEntity, Long> {
    Optional<InventarioSedeEntity> findByEmpresaIdAndSedeIdAndBodegaIdAndProductoIdAndDeletedAtIsNull(
            Long empresaId, Long sedeId, Long bodegaId, Long productoId);
    Optional<InventarioSedeEntity> findByIdAndEmpresaIdAndDeletedAtIsNull(Long id, Long empresaId);
}
