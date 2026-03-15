package com.cloud_technological.edna_erp.modules.configuracion.repositories.jpa;

import com.cloud_technological.edna_erp.modules.configuracion.entities.ConfiguracionEmpresaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ConfiguracionEmpresaJPARepository extends JpaRepository<ConfiguracionEmpresaEntity, Long> {
    boolean existsByClaveAndEmpresaIdAndDeletedAtIsNull(String clave, Long empresaId);
    boolean existsByClaveAndEmpresaIdAndIdNotAndDeletedAtIsNull(String clave, Long empresaId, Long id);
    Optional<ConfiguracionEmpresaEntity> findByIdAndEmpresaIdAndDeletedAtIsNull(Long id, Long empresaId);
    Optional<ConfiguracionEmpresaEntity> findByClaveAndEmpresaIdAndDeletedAtIsNull(String clave, Long empresaId);
}
