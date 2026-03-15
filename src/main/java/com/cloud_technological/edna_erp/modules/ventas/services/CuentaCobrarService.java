package com.cloud_technological.edna_erp.modules.ventas.services;

import com.cloud_technological.edna_erp.modules.ventas.dto.cuentacobrar.CuentaCobrarDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.cuentacobrar.CuentaCobrarTableDto;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.data.domain.PageImpl;

public interface CuentaCobrarService {
    PageImpl<CuentaCobrarTableDto> listar(PageableDto<?> pageable, Long terceroId);
    CuentaCobrarDto obtenerPorId(Long id);
}
