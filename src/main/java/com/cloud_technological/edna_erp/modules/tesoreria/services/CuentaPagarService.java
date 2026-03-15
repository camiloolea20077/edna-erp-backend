package com.cloud_technological.edna_erp.modules.tesoreria.services;

import com.cloud_technological.edna_erp.modules.tesoreria.dto.cuentapagar.CuentaPagarDto;
import com.cloud_technological.edna_erp.modules.tesoreria.dto.cuentapagar.CuentaPagarTableDto;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.data.domain.PageImpl;

public interface CuentaPagarService {
    PageImpl<CuentaPagarTableDto> listar(PageableDto<?> pageable, Long terceroId);
    CuentaPagarDto obtenerPorId(Long id);
}
