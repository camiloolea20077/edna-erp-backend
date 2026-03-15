package com.cloud_technological.edna_erp.modules.contabilidad.services;

import com.cloud_technological.edna_erp.modules.contabilidad.dto.centrocosto.CentroCostoDto;
import com.cloud_technological.edna_erp.modules.contabilidad.dto.centrocosto.CentroCostoTableDto;
import com.cloud_technological.edna_erp.modules.contabilidad.dto.centrocosto.CreateCentroCostoDto;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.data.domain.PageImpl;

import java.util.List;

public interface CentroCostoService {
    PageImpl<CentroCostoTableDto> listar(PageableDto<?> pageable);
    List<CentroCostoTableDto> listarPorPadre(Long centroPadreId);
    CentroCostoDto obtenerPorId(Long id);
    CentroCostoDto crear(CreateCentroCostoDto dto);
    void eliminar(Long id);
}
