package com.cloud_technological.edna_erp.modules.tesoreria.repositories.jpa;

import com.cloud_technological.edna_erp.modules.tesoreria.entities.AperturaCajaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AperturaCajaJPARepository extends JpaRepository<AperturaCajaEntity, Long> {
    Optional<AperturaCajaEntity> findByIdAndDeletedAtIsNull(Long id);
    boolean existsByCajaIdAndEstadoAndDeletedAtIsNull(Long cajaId, Short estado);
}
