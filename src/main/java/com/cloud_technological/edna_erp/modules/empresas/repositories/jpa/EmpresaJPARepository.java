package com.cloud_technological.edna_erp.modules.empresas.repositories.jpa;

import com.cloud_technological.edna_erp.modules.empresas.entities.EmpresaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface EmpresaJPARepository extends JpaRepository<EmpresaEntity, Long> {
    boolean existsByNitAndDeletedAtIsNull(String nit);
    boolean existsByNitAndIdNotAndDeletedAtIsNull(String nit, Long id);
    Optional<EmpresaEntity> findByIdAndDeletedAtIsNull(Long id);
}
