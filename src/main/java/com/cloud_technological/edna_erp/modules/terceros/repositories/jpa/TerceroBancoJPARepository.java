package com.cloud_technological.edna_erp.modules.terceros.repositories.jpa;

import com.cloud_technological.edna_erp.modules.terceros.entities.TerceroBancoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface TerceroBancoJPARepository extends JpaRepository<TerceroBancoEntity, Long> {
    boolean existsByNumeroCuentaAndTerceroIdAndDeletedAtIsNull(String numeroCuenta, Long terceroId);
    Optional<TerceroBancoEntity> findByIdAndTerceroIdAndDeletedAtIsNull(Long id, Long terceroId);
}
