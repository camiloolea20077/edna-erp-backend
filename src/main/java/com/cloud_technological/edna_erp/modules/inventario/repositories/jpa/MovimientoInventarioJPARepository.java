package com.cloud_technological.edna_erp.modules.inventario.repositories.jpa;

import com.cloud_technological.edna_erp.modules.inventario.entities.MovimientoInventarioEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface MovimientoInventarioJPARepository extends JpaRepository<MovimientoInventarioEntity, Long> {
    Optional<MovimientoInventarioEntity> findByIdAndEmpresaIdAndDeletedAtIsNull(Long id, Long empresaId);
}
