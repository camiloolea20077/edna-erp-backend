package com.cloud_technological.edna_erp.modules.terceros.repositories.jpa;

import com.cloud_technological.edna_erp.modules.terceros.entities.BancoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface BancoJPARepository extends JpaRepository<BancoEntity, Long> {
    boolean existsByCodigoIgnoreCaseAndDeletedAtIsNull(String codigo);
    boolean existsByCodigoIgnoreCaseAndIdNotAndDeletedAtIsNull(String codigo, Long id);
    Optional<BancoEntity> findByIdAndDeletedAtIsNull(Long id);
}
