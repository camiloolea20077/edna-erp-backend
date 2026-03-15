package com.cloud_technological.edna_erp.modules.tesoreria.repositories.jpa;

import com.cloud_technological.edna_erp.modules.tesoreria.entities.EgresoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EgresoJPARepository extends JpaRepository<EgresoEntity, Long> {
    Optional<EgresoEntity> findByIdAndEmpresaIdAndDeletedAtIsNull(Long id, Long empresaId);
    boolean existsByNumeroDocumentoAndEmpresaIdAndDeletedAtIsNull(String numeroDocumento, Long empresaId);
}
