package com.cloud_technological.edna_erp.modules.tesoreria.repositories.jpa;

import com.cloud_technological.edna_erp.modules.tesoreria.entities.CuentaBancariaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CuentaBancariaJPARepository extends JpaRepository<CuentaBancariaEntity, Long> {
    Optional<CuentaBancariaEntity> findByIdAndEmpresaIdAndDeletedAtIsNull(Long id, Long empresaId);
    boolean existsByNumeroCuentaAndEmpresaIdAndDeletedAtIsNull(String numeroCuenta, Long empresaId);
}
