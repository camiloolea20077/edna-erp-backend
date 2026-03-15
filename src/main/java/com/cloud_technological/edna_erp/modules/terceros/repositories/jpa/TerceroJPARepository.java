package com.cloud_technological.edna_erp.modules.terceros.repositories.jpa;

import com.cloud_technological.edna_erp.modules.terceros.entities.TerceroEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface TerceroJPARepository extends JpaRepository<TerceroEntity, Long> {
    boolean existsByNumeroDocumentoAndEmpresaIdAndDeletedAtIsNull(String numeroDocumento, Long empresaId);
    boolean existsByNumeroDocumentoAndEmpresaIdAndIdNotAndDeletedAtIsNull(String numeroDocumento, Long empresaId, Long id);
    Optional<TerceroEntity> findByIdAndEmpresaIdAndDeletedAtIsNull(Long id, Long empresaId);
}
