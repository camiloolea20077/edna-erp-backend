package com.cloud_technological.edna_erp.modules.tesoreria.repositories.jpa;

import com.cloud_technological.edna_erp.modules.tesoreria.entities.CuentaPagarEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CuentaPagarJPARepository extends JpaRepository<CuentaPagarEntity, Long> {
    Optional<CuentaPagarEntity> findByIdAndEmpresaId(Long id, Long empresaId);
}
