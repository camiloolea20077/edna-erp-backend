package com.cloud_technological.edna_erp.modules.tesoreria.repositories.jpa;

import com.cloud_technological.edna_erp.modules.tesoreria.entities.MovimientoBancarioEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MovimientoBancarioJPARepository extends JpaRepository<MovimientoBancarioEntity, Long> {
}
