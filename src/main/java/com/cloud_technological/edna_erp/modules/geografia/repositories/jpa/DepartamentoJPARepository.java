package com.cloud_technological.edna_erp.modules.geografia.repositories.jpa;

import com.cloud_technological.edna_erp.modules.geografia.entities.DepartamentoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface DepartamentoJPARepository extends JpaRepository<DepartamentoEntity, Long> {
    boolean existsByPaisIdAndNombreIgnoreCaseAndDeletedAtIsNull(Long paisId, String nombre);
    boolean existsByPaisIdAndNombreIgnoreCaseAndIdNotAndDeletedAtIsNull(Long paisId, String nombre, Long id);
    Optional<DepartamentoEntity> findByIdAndDeletedAtIsNull(Long id);
}
