package com.cloud_technological.edna_erp.modules.ventas.repositories.jpa;

import com.cloud_technological.edna_erp.modules.ventas.entities.CuentaCobrarEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CuentaCobrarJPARepository extends JpaRepository<CuentaCobrarEntity, Long> {
    Optional<CuentaCobrarEntity> findByIdAndEmpresaId(Long id, Long empresaId);
}
