package com.cloud_technological.edna_erp.modules.terceros.services;

import com.cloud_technological.edna_erp.modules.terceros.dto.tercero.CreateTerceroDto;
import com.cloud_technological.edna_erp.modules.terceros.dto.tercero.TerceroDto;
import com.cloud_technological.edna_erp.modules.terceros.dto.tercero.TerceroTableDto;
import com.cloud_technological.edna_erp.modules.terceros.dto.tercero.UpdateTerceroDto;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.data.domain.PageImpl;

public interface TerceroService {
    PageImpl<TerceroTableDto> listar(PageableDto<?> pageable, Long tipoTerceroId);
    TerceroDto obtenerPorId(Long id);
    TerceroDto crear(CreateTerceroDto dto);
    TerceroDto actualizar(Long id, UpdateTerceroDto dto);
    void eliminar(Long id);
}
