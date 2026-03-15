package com.cloud_technological.edna_erp.modules.tesoreria.services;

import com.cloud_technological.edna_erp.modules.tesoreria.dto.caja.CajaDto;
import com.cloud_technological.edna_erp.modules.tesoreria.dto.caja.CajaTableDto;
import com.cloud_technological.edna_erp.modules.tesoreria.dto.caja.CreateCajaDto;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.data.domain.PageImpl;

public interface CajaService {
    PageImpl<CajaTableDto> listar(PageableDto<?> pageable);
    CajaDto obtenerPorId(Long id);
    CajaDto crear(CreateCajaDto dto);
    void eliminar(Long id);
}
