package com.cloud_technological.edna_erp.modules.productos.repositories.jpa;

import com.cloud_technological.edna_erp.modules.productos.entities.ProductoUnidadEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ProductoUnidadJPARepository extends JpaRepository<ProductoUnidadEntity, Long> {
    boolean existsByProductoIdAndUnidadMedidaIdAndDeletedAtIsNull(Long productoId, Long unidadMedidaId);
    Optional<ProductoUnidadEntity> findByIdAndProductoIdAndDeletedAtIsNull(Long id, Long productoId);
}
