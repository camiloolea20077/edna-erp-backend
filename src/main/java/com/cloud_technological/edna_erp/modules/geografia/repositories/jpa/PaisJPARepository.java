package com.cloud_technological.edna_erp.modules.geografia.repositories.jpa;

import com.cloud_technological.edna_erp.modules.geografia.entities.PaisEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface PaisJPARepository extends JpaRepository<PaisEntity, Long> {
    boolean existsByCodigoIso2AndDeletedAtIsNull(String codigoIso2);
    boolean existsByCodigoIso2AndIdNotAndDeletedAtIsNull(String codigoIso2, Long id);
    Optional<PaisEntity> findByIdAndDeletedAtIsNull(Long id);
}
