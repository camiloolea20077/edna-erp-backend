package com.cloud_technological.edna_erp.modules.tesoreria.services;

import com.cloud_technological.edna_erp.modules.tesoreria.dto.egreso.CreateEgresoDto;
import com.cloud_technological.edna_erp.modules.tesoreria.dto.egreso.EgresoDetalleDto;
import com.cloud_technological.edna_erp.modules.tesoreria.dto.egreso.EgresoDto;
import com.cloud_technological.edna_erp.modules.tesoreria.dto.egreso.EgresoTableDto;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.data.domain.PageImpl;

import java.util.List;

public interface EgresoService {
    PageImpl<EgresoTableDto> listar(PageableDto<?> pageable);
    EgresoDto obtenerPorId(Long id);
    List<EgresoDetalleDto> listarDetalle(Long egresoId);
    EgresoDto crear(CreateEgresoDto dto);
    void eliminar(Long id);
}
