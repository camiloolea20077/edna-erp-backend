package com.cloud_technological.edna_erp.modules.inventario.repositories.jpa;

import com.cloud_technological.edna_erp.modules.inventario.entities.BodegaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface BodegaJPARepository extends JpaRepository<BodegaEntity, Long> {
    boolean existsByCodigoIgnoreCaseAndEmpresaIdAndSedeIdAndDeletedAtIsNull(String codigo, Long empresaId, Long sedeId);
    boolean existsByCodigoIgnoreCaseAndEmpresaIdAndSedeIdAndIdNotAndDeletedAtIsNull(String codigo, Long empresaId, Long sedeId, Long id);
    long countByEmpresaIdAndSedeIdAndDeletedAtIsNull(Long empresaId, Long sedeId);
    Optional<BodegaEntity> findByIdAndEmpresaIdAndDeletedAtIsNull(Long id, Long empresaId);
}
