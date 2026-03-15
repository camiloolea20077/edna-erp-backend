package com.cloud_technological.edna_erp.modules.contabilidad.services;

import com.cloud_technological.edna_erp.modules.contabilidad.dto.periodocontable.CreatePeriodoContableDto;
import com.cloud_technological.edna_erp.modules.contabilidad.dto.periodocontable.PeriodoContableDto;
import com.cloud_technological.edna_erp.modules.contabilidad.dto.periodocontable.PeriodoContableTableDto;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.data.domain.PageImpl;

public interface PeriodoContableService {
    PageImpl<PeriodoContableTableDto> listar(PageableDto<?> pageable);
    PeriodoContableDto obtenerPorId(Long id);
    PeriodoContableDto crear(CreatePeriodoContableDto dto);
    PeriodoContableDto cerrar(Long id);
    void eliminar(Long id);
}
