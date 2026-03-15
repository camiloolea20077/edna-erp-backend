package com.cloud_technological.edna_erp.modules.productos.repositories.jpa;

import com.cloud_technological.edna_erp.modules.productos.entities.ProductoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ProductoJPARepository extends JpaRepository<ProductoEntity, Long> {
    boolean existsByCodigoIgnoreCaseAndEmpresaIdAndDeletedAtIsNull(String codigo, Long empresaId);
    boolean existsByCodigoIgnoreCaseAndEmpresaIdAndIdNotAndDeletedAtIsNull(String codigo, Long empresaId, Long id);
    Optional<ProductoEntity> findByIdAndEmpresaIdAndDeletedAtIsNull(Long id, Long empresaId);
}
