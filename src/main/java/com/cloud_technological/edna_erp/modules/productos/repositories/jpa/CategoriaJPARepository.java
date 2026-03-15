package com.cloud_technological.edna_erp.modules.productos.repositories.jpa;

import com.cloud_technological.edna_erp.modules.productos.entities.CategoriaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CategoriaJPARepository extends JpaRepository<CategoriaEntity, Long> {
    boolean existsByCodigoIgnoreCaseAndEmpresaIdAndDeletedAtIsNull(String codigo, Long empresaId);
    boolean existsByCodigoIgnoreCaseAndEmpresaIdAndIdNotAndDeletedAtIsNull(String codigo, Long empresaId, Long id);
    Optional<CategoriaEntity> findByIdAndEmpresaIdAndDeletedAtIsNull(Long id, Long empresaId);
}
