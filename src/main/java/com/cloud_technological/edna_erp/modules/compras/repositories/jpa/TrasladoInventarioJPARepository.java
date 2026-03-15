package com.cloud_technological.edna_erp.modules.compras.repositories.jpa;

import com.cloud_technological.edna_erp.modules.compras.entities.TrasladoInventarioEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TrasladoInventarioJPARepository extends JpaRepository<TrasladoInventarioEntity, Long> {
    boolean existsByNumeroDocumentoAndEmpresaIdAndDeletedAtIsNull(String numeroDocumento, Long empresaId);
    Optional<TrasladoInventarioEntity> findByIdAndEmpresaIdAndDeletedAtIsNull(Long id, Long empresaId);
}
