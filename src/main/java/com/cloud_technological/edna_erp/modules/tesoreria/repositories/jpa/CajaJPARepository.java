package com.cloud_technological.edna_erp.modules.tesoreria.repositories.jpa;

import com.cloud_technological.edna_erp.modules.tesoreria.entities.CajaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CajaJPARepository extends JpaRepository<CajaEntity, Long> {
    Optional<CajaEntity> findByIdAndEmpresaIdAndDeletedAtIsNull(Long id, Long empresaId);
    boolean existsByNombreAndEmpresaIdAndDeletedAtIsNull(String nombre, Long empresaId);
}
