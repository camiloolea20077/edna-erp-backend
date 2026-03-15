package com.cloud_technological.edna_erp.modules.empresas.repositories.jpa;

import com.cloud_technological.edna_erp.modules.empresas.entities.SedeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface SedeJPARepository extends JpaRepository<SedeEntity, Long> {
    boolean existsByEmpresaIdAndCodigoAndDeletedAtIsNull(Long empresaId, String codigo);
    boolean existsByEmpresaIdAndCodigoAndIdNotAndDeletedAtIsNull(Long empresaId, String codigo, Long id);
    Optional<SedeEntity> findByIdAndEmpresaIdAndDeletedAtIsNull(Long id, Long empresaId);
    long countByEmpresaIdAndDeletedAtIsNull(Long empresaId);
}
