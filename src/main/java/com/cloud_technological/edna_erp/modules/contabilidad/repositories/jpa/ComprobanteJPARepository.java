package com.cloud_technological.edna_erp.modules.contabilidad.repositories.jpa;

import com.cloud_technological.edna_erp.modules.contabilidad.entities.ComprobanteEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ComprobanteJPARepository extends JpaRepository<ComprobanteEntity, Long> {
    Optional<ComprobanteEntity> findByIdAndEmpresaIdAndDeletedAtIsNull(Long id, Long empresaId);
    boolean existsByNumeroDocumentoAndEmpresaIdAndDeletedAtIsNull(String numeroDocumento, Long empresaId);
}
