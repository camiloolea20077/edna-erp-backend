package com.cloud_technological.edna_erp.modules.seguridad.roles.repositories.jpa;

import com.cloud_technological.edna_erp.modules.seguridad.roles.entities.RolEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface RolJPARepository extends JpaRepository<RolEntity, Long> {
    Optional<RolEntity> findByIdAndEmpresaIdAndDeletedAtIsNull(Long id, Long empresaId);
    boolean existsByNombreIgnoreCaseAndEmpresaIdAndDeletedAtIsNull(String nombre, Long empresaId);
    boolean existsByNombreIgnoreCaseAndEmpresaIdAndIdNotAndDeletedAtIsNull(String nombre, Long empresaId, Long id);
    Optional<RolEntity> findByNombreIgnoreCaseAndDeletedAtIsNull(String nombre);
}
