package com.cloud_technological.edna_erp.modules.tesoreria.services;

import com.cloud_technological.edna_erp.modules.tesoreria.dto.movimientocaja.CreateMovimientoCajaDto;
import com.cloud_technological.edna_erp.modules.tesoreria.dto.movimientocaja.MovimientoCajaTableDto;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.data.domain.PageImpl;

public interface MovimientoCajaService {
    PageImpl<MovimientoCajaTableDto> listar(PageableDto<?> pageable, Long aperturaId);
    void crear(CreateMovimientoCajaDto dto);
    void eliminar(Long id);
}
