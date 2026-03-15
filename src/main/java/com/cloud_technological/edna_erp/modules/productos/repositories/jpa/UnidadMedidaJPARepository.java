package com.cloud_technological.edna_erp.modules.productos.repositories.jpa;

import com.cloud_technological.edna_erp.modules.productos.entities.UnidadMedidaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UnidadMedidaJPARepository extends JpaRepository<UnidadMedidaEntity, Long> {
    boolean existsByCodigoIgnoreCaseAndEmpresaIdAndDeletedAtIsNull(String codigo, Long empresaId);
    boolean existsByCodigoIgnoreCaseAndEmpresaIdAndIdNotAndDeletedAtIsNull(String codigo, Long empresaId, Long id);
    Optional<UnidadMedidaEntity> findByIdAndEmpresaIdAndDeletedAtIsNull(Long id, Long empresaId);
}
