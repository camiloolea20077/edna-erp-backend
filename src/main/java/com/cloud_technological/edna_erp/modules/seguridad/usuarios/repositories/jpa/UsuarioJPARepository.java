package com.cloud_technological.edna_erp.modules.seguridad.usuarios.repositories.jpa;

import com.cloud_technological.edna_erp.modules.seguridad.usuarios.entities.UsuarioEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UsuarioJPARepository extends JpaRepository<UsuarioEntity, Long> {
    Optional<UsuarioEntity> findByEmailAndDeletedAtIsNull(String email);
    boolean existsByEmailAndDeletedAtIsNull(String email);
    boolean existsByEmailAndIdNotAndDeletedAtIsNull(String email, Long id);
    Optional<UsuarioEntity> findByIdAndEmpresaIdAndDeletedAtIsNull(Long id, Long empresaId);
    boolean existsByEmpresaIdAndDeletedAtIsNull(Long empresaId);
}
