package com.cloud_technological.edna_erp.modules.empresas.services;

import com.cloud_technological.edna_erp.modules.empresas.dto.sede.CreateSedeDto;
import com.cloud_technological.edna_erp.modules.empresas.dto.sede.SedeDto;
import com.cloud_technological.edna_erp.modules.empresas.dto.sede.SedeTableDto;
import com.cloud_technological.edna_erp.modules.empresas.dto.sede.UpdateSedeDto;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.data.domain.PageImpl;

public interface SedeService {
    PageImpl<SedeTableDto> listar(PageableDto<?> pageable);
    SedeDto obtenerPorId(Long id);
    SedeDto crear(CreateSedeDto dto);
    SedeDto actualizar(Long id, UpdateSedeDto dto);
    void eliminar(Long id);
}
