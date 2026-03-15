package com.cloud_technological.edna_erp.modules.terceros.repositories.jpa;

import com.cloud_technological.edna_erp.modules.terceros.entities.TerceroContactoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface TerceroContactoJPARepository extends JpaRepository<TerceroContactoEntity, Long> {
    Optional<TerceroContactoEntity> findByIdAndTerceroIdAndDeletedAtIsNull(Long id, Long terceroId);
}
