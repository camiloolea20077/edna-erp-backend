package com.cloud_technological.edna_erp.modules.core.auditoria.repositories.jpa;

import com.cloud_technological.edna_erp.modules.core.auditoria.entities.AuditoriaLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditoriaLogJPARepository extends JpaRepository<AuditoriaLogEntity, Long> {
}
