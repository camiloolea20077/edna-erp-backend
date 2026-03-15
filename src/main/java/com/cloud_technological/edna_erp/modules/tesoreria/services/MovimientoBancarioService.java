package com.cloud_technological.edna_erp.modules.tesoreria.services;

import com.cloud_technological.edna_erp.modules.tesoreria.dto.movimientobancario.CreateMovimientoBancarioDto;
import com.cloud_technological.edna_erp.modules.tesoreria.dto.movimientobancario.MovimientoBancarioTableDto;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.data.domain.PageImpl;

public interface MovimientoBancarioService {
    PageImpl<MovimientoBancarioTableDto> listar(PageableDto<?> pageable, Long cuentaBancariaId);
    void crear(CreateMovimientoBancarioDto dto);
    void eliminar(Long id);
}
