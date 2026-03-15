package com.cloud_technological.edna_erp.modules.geografia.repositories.jpa;

import com.cloud_technological.edna_erp.modules.geografia.entities.CiudadEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface CiudadJPARepository extends JpaRepository<CiudadEntity, Long> {
    boolean existsByDepartamentoIdAndNombreIgnoreCaseAndDeletedAtIsNull(Long departamentoId, String nombre);
    boolean existsByDepartamentoIdAndNombreIgnoreCaseAndIdNotAndDeletedAtIsNull(Long departamentoId, String nombre, Long id);
    Optional<CiudadEntity> findByIdAndDeletedAtIsNull(Long id);
}
