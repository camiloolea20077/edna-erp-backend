package com.cloud_technological.edna_erp.modules.listas.repositories.jpa;

import com.cloud_technological.edna_erp.modules.listas.entities.ListaItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ListaItemJPARepository extends JpaRepository<ListaItemEntity, Long> {
    boolean existsByListaIdAndCodigoAndDeletedAtIsNull(Long listaId, String codigo);
    boolean existsByListaIdAndCodigoAndIdNotAndDeletedAtIsNull(Long listaId, String codigo, Long id);
    Optional<ListaItemEntity> findByIdAndDeletedAtIsNull(Long id);
    List<ListaItemEntity> findByListaIdAndDeletedAtIsNullAndActivoOrderByOrdenVisual(Long listaId, Short activo);
}
