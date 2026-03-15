package com.cloud_technological.edna_erp.modules.seguridad.modulos.repositories.jpa;

import com.cloud_technological.edna_erp.modules.seguridad.modulos.entities.ModuloEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ModuloJPARepository extends JpaRepository<ModuloEntity, Long> {
    boolean existsByCodigoIgnoreCaseAndDeletedAtIsNull(String codigo);
    boolean existsByCodigoIgnoreCaseAndIdNotAndDeletedAtIsNull(String codigo, Long id);
    Optional<ModuloEntity> findByIdAndDeletedAtIsNull(Long id);
}
