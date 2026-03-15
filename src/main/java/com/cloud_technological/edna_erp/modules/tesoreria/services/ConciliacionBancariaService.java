package com.cloud_technological.edna_erp.modules.tesoreria.services;

import com.cloud_technological.edna_erp.modules.tesoreria.dto.conciliacion.ConciliacionBancariaTableDto;
import com.cloud_technological.edna_erp.modules.tesoreria.dto.conciliacion.CreateConciliacionBancariaDto;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.data.domain.PageImpl;

public interface ConciliacionBancariaService {
    PageImpl<ConciliacionBancariaTableDto> listar(PageableDto<?> pageable, Long cuentaBancariaId);
    void crear(CreateConciliacionBancariaDto dto);
    void eliminar(Long id);
}
