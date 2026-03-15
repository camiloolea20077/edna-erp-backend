package com.cloud_technological.edna_erp.modules.geografia.services;

import com.cloud_technological.edna_erp.modules.geografia.dto.pais.CreatePaisDto;
import com.cloud_technological.edna_erp.modules.geografia.dto.pais.PaisDto;
import com.cloud_technological.edna_erp.modules.geografia.dto.pais.PaisTableDto;
import com.cloud_technological.edna_erp.modules.geografia.dto.pais.UpdatePaisDto;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.data.domain.PageImpl;

public interface PaisService {
    PageImpl<PaisTableDto> listar(PageableDto<?> pageable);
    PaisDto obtenerPorId(Long id);
    PaisDto crear(CreatePaisDto dto);
    PaisDto actualizar(Long id, UpdatePaisDto dto);
    void eliminar(Long id);
}
