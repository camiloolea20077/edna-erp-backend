package com.cloud_technological.edna_erp.modules.configuracion.repositories.jpa;

import com.cloud_technological.edna_erp.modules.configuracion.entities.ParametroSistemaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ParametroSistemaJPARepository extends JpaRepository<ParametroSistemaEntity, Long> {
    boolean existsByClaveIgnoreCaseAndDeletedAtIsNull(String clave);
    boolean existsByClaveIgnoreCaseAndIdNotAndDeletedAtIsNull(String clave, Long id);
    Optional<ParametroSistemaEntity> findByIdAndDeletedAtIsNull(Long id);
    Optional<ParametroSistemaEntity> findByClaveAndDeletedAtIsNull(String clave);
}
