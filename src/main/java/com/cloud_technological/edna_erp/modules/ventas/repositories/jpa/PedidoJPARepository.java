package com.cloud_technological.edna_erp.modules.ventas.repositories.jpa;

import com.cloud_technological.edna_erp.modules.ventas.entities.PedidoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PedidoJPARepository extends JpaRepository<PedidoEntity, Long> {
    boolean existsByNumeroDocumentoAndEmpresaIdAndDeletedAtIsNull(String numeroDocumento, Long empresaId);
    Optional<PedidoEntity> findByIdAndEmpresaIdAndDeletedAtIsNull(Long id, Long empresaId);
}
