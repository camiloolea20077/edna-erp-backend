package com.cloud_technological.edna_erp.modules.tesoreria.services;

import com.cloud_technological.edna_erp.modules.tesoreria.dto.cuentabancaria.CreateCuentaBancariaDto;
import com.cloud_technological.edna_erp.modules.tesoreria.dto.cuentabancaria.CuentaBancariaDto;
import com.cloud_technological.edna_erp.modules.tesoreria.dto.cuentabancaria.CuentaBancariaTableDto;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.data.domain.PageImpl;

public interface CuentaBancariaService {
    PageImpl<CuentaBancariaTableDto> listar(PageableDto<?> pageable);
    CuentaBancariaDto obtenerPorId(Long id);
    CuentaBancariaDto crear(CreateCuentaBancariaDto dto);
    void eliminar(Long id);
}
