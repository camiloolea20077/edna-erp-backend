package com.cloud_technological.edna_erp.modules.listas.repositories.jpa;

import com.cloud_technological.edna_erp.modules.listas.entities.ListaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface ListaJPARepository extends JpaRepository<ListaEntity, Long> {
    boolean existsByCodigoAndEmpresaIdAndDeletedAtIsNull(String codigo, Long empresaId);
    boolean existsByCodigoAndEmpresaIdAndIdNotAndDeletedAtIsNull(String codigo, Long empresaId, Long id);
    Optional<ListaEntity> findByIdAndDeletedAtIsNull(Long id);
}
